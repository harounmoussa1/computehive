"""Classifieur tabulaire : data/<DATASET>/data.csv, colonnes numériques, dernière colonne = classe entière."""
import json
import os
from pathlib import Path

import torch
from torch import nn


def find_up(name):
    """Cherche job.json ou data/ depuis le dossier courant puis celui du script."""
    for start in (Path.cwd(), Path(__file__).resolve().parent):
        for folder in (start, *start.parents):
            if (folder / name).exists():
                return folder / name
    raise FileNotFoundError(name)


# ⚠ Format à vérifier dans docs/worker-protocol.md de l'agent : ces deux fonctions sont les seules à adapter.
def report_progress(epoch, total, loss):
    print(f"PROGRESS epoch={epoch} total={total} loss={loss:.4f} percent={100 * epoch / total:.1f}", flush=True)


def report_done(accuracy, result_path):
    print(f"DONE accuracy={accuracy:.4f} result={result_path}", flush=True)


def main():
    config = json.loads(find_up("job.json").read_text())
    torch.manual_seed(0)
    device = "cuda" if torch.cuda.is_available() else "cpu"

    csv = find_up("data") / config["dataset"] / "data.csv"
    rows = [[float(v) for v in line.split(",")] for line in csv.read_text().splitlines()[1:] if line.strip()]
    table = torch.tensor(rows)
    table = table[torch.randperm(len(table))]
    x, y = table[:, :-1], table[:, -1].long()
    split = int(0.8 * len(table))
    mean, std = x[:split].mean(0), x[:split].std(0) + 1e-8
    x = (x - mean) / std
    x, y = x.to(device), y.to(device)
    classes = int(y.max()) + 1

    model = nn.Sequential(nn.Linear(x.shape[1], 64), nn.ReLU(), nn.Linear(64, classes)).to(device)
    optimizer = torch.optim.Adam(model.parameters(), lr=config["learning_rate"])
    loss_fn = nn.CrossEntropyLoss()
    epochs, batch = config["epochs"], config["batch_size"]

    for epoch in range(1, epochs + 1):
        total = 0.0
        for idx in torch.randperm(split).split(batch):
            optimizer.zero_grad()
            loss = loss_fn(model(x[idx]), y[idx])
            loss.backward()
            optimizer.step()
            total += loss.item() * len(idx)
        report_progress(epoch, epochs, total / split)

    with torch.no_grad():
        accuracy = (model(x[split:]).argmax(1) == y[split:]).float().mean().item()
    result = os.path.abspath("model.pt")
    torch.save({"state": model.cpu().state_dict(), "mean": mean, "std": std, "classes": classes}, result)
    report_done(accuracy, result)


if __name__ == "__main__":
    main()
