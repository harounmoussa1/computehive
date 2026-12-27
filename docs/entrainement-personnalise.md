# Lancer un entraînement personnalisé (job CUSTOM)

## 1. Préparer
- **Code** : un dossier contenant au moins un `.py` (zip ≤ 50 Mo). Exemple : `examples/custom-training/code/src/train.py`.
- **Données** : un dossier (zip ≤ 10 Go). Pour l'exemple : `data.csv` avec une ligne d'en-tête, des colonnes
  numériques, et en dernière colonne la classe (0, 1, 2…).
- L'agent dézippe le code dans `code/`, les données dans `data/<nom du dataset>/` et écrit votre `config` dans `job.json`.
- Les bibliothèques (PyTorch…) doivent être disponibles sur les PC workers : le serveur n'installe rien.

## 2. Règles du script
- Lire ses hyperparamètres dans `job.json` : pour un job CUSTOM, `params` n'est pas utilisé par l'agent.
- `params.epochs` doit égaler le nombre d'epochs du script, sinon le serveur refuse la progression.
- Afficher la progression et la fin au format attendu par l'agent. **Ce format est défini côté agent**
  (`docs/worker-protocol.md`, absent de l'archive fournie). Les lignes `PROGRESS` / `DONE result=` de l'exemple
  sont à vérifier avant usage. Il en va de même pour les checkpoints : l'exemple n'en écrit pas, donc une
  réattribution repart de zéro.

## 3. Soumettre
```bash
pip install requests
export CH_URL=http://SERVEUR:8080 CH_EMAIL=moi@exemple.tn CH_PASSWORD=...
cd examples/custom-training
python submit.py code /chemin/vers/dossier_data
```
Le script téléverse le code (`POST /api/library/code/{nom}`) et les données (`/api/library/datasets/{nom}`),
crée le job (`POST /api/jobs`), suit son avancement puis télécharge `model.pt` (`GET /api/jobs/{id}/result`).

## Adapter à un autre problème
Changez le chargement des données, `model`, la fonction de perte et la métrique dans `train.py`, et `CONFIG` dans
`submit.py`. Testez d'abord le script sur votre PC avec un `job.json` et un dossier `data/mydata/` à côté.
