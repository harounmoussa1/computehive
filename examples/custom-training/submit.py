"""Envoie le code et les données puis soumet un job CUSTOM.

    CH_EMAIL=... CH_PASSWORD=... python submit.py dossier_code dossier_data
"""
import io
import json
import os
import sys
import time
import zipfile
from pathlib import Path

import requests

BASE = os.environ.get("CH_URL", "http://localhost:8080")
DATASET = "mydata"
CONFIG = {"dataset": DATASET, "epochs": 10, "learning_rate": 0.001, "batch_size": 64}

http = requests.Session()


def call(method, path, **kwargs):
    if method != "GET":
        if "XSRF-TOKEN" not in http.cookies:
            http.get(BASE + "/api/auth/csrf").raise_for_status()
        # Le serveur attend dans l'en-tête la valeur du cookie, pas celle renvoyée par /api/auth/csrf.
        kwargs.setdefault("headers", {})["X-XSRF-TOKEN"] = http.cookies["XSRF-TOKEN"]
    response = http.request(method, BASE + path, **kwargs)
    if not response.ok:
        sys.exit(f"{method} {path} -> {response.status_code}: {response.text}")
    return response


def zipped(folder):
    buffer = io.BytesIO()
    with zipfile.ZipFile(buffer, "w", zipfile.ZIP_DEFLATED) as archive:
        for path in sorted(Path(folder).rglob("*")):
            if path.is_file() and "__pycache__" not in path.parts:
                archive.write(path, path.relative_to(folder).as_posix())
    return buffer.getvalue()


def upload(section, name, folder):
    return call("POST", f"/api/library/{section}/{name}", data=zipped(folder),
                headers={"Content-Type": "application/zip"}).json()["id"]


def main(code_dir, data_dir):
    call("POST", "/api/auth/login", json={"email": os.environ["CH_EMAIL"], "password": os.environ["CH_PASSWORD"]})
    code_id = upload("code", f"train-{int(time.time())}", code_dir)
    existing = [f for f in call("GET", "/api/library?kind=DATASET").json() if f["name"] == DATASET]
    # Un jeu de données déjà envoyé sous ce nom est réutilisé ; changez DATASET s'il a changé.
    data_id = existing[0]["id"] if existing else upload("datasets", DATASET, data_dir)
    job = call("POST", "/api/jobs", json={
        "name": "custom-demo",
        "type": "CUSTOM",
        "params": {"epochs": CONFIG["epochs"], "learningRate": CONFIG["learning_rate"],
                   "batchSize": CONFIG["batch_size"]},
        "requirements": {"gpu": True, "minGpuMemoryMb": 2048, "maxRuntimeSeconds": 3600},
        "code": {"codeFileId": code_id, "entrypoint": "src/train.py", "datasetFileIds": [data_id],
                 "config": json.dumps(CONFIG)},
    }).json()
    print("job", job["id"])
    while job["status"] not in ("DONE", "FAILED", "CANCELLED"):
        time.sleep(5)
        job = call("GET", f"/api/jobs/{job['id']}").json()
        print(job["status"], f"{job['progress']:.0f}%")
    if job["status"] == "DONE" and job.get("result"):
        with call("GET", f"/api/jobs/{job['id']}/result", stream=True) as response, open("model.pt", "wb") as out:
            for chunk in response.iter_content(1 << 20):
                out.write(chunk)
        print("modèle enregistré : model.pt")
    else:
        print(job.get("failureReason") or "aucun fichier de résultat")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    main(sys.argv[1], sys.argv[2])
