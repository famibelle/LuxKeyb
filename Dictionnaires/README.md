# �� LUXEMBURGISH KEYBOARD™ - PIPELINE UNIQUE

## Vue d'ensemble

Ce répertoire contient le **pipeline unique automatique** pour le système de clavier luxembourgeois intelligent. Plus besoin de menus ou d'interactions - tout s'exécute automatiquement !

## 🚀 Utilisation Ultra-Simple

### Pipeline Créole (Original)
```bash
python KreyolComplet.py
```

### Pipeline Luxembourgeois (Nouveau)
```bash
python LuxembourgishComplet.py
python generate_lod_forms.py    # formes du LOD, APRÈS le pipeline
python generate_cloze.py        # jeu « Wuertlück », APRÈS le pipeline
python generate_translations.py # gloses, APRÈS generate_lod_forms.py
```

Les trois derniers ne reconstruisent rien : ils **lisent** les actifs que le
pipeline vient d'écrire. `generate_cloze.py` en tire jusqu'à 1 600 phrases à trous
(`luxemburgish_cloze.json`), toutes prises parmi les exemples du LOD que le
ZLS a traduits en français, allemand et anglais ; le lancer avant produirait un jeu calé sur
l'ancien modèle. `generate_lod_forms.py` en soustrait les 85 000 formes que le
LOD atteste et que le corpus ignore (`luxemburgish_lod_forms.json`), et
`generate_translations.py` glose les deux ensembles — d'où son rang. Tous
acceptent `--strict`, que la CI utilise.

Après `generate_cloze.py`, lancer `python generate_ouerwuert_liens.py` : il relie
les mots des phrases d'Ouerwuert à leurs traductions française, allemande et
anglaise, d'après `ouerwuert_liens_fr.tsv`, `_de.tsv` et `_en.tsv`, écrits
phrase par phrase. Il s'arrête si une phrase ou sa
traduction a changé, et dit laquelle : ses liens sont à refaire. Une phrase
nouvelle se joue sans liens, et `OuerwuertTest` la signale.

C'est tout ! Le pipeline fait **TOUT** automatiquement :

- ✅ Récupération des données Hugging Face (transcriptions gouvernementales)
- ✅ Extraction depuis la colonne "transcription"
- ✅ Création/enrichissement du dictionnaire luxembourgeois
- ✅ Génération des N-grams adaptés au luxembourgeois
- ✅ Support des caractères spéciaux (ä, ë, é, ö, ü)
- ✅ Analyses statistiques complètes
- ✅ Sauvegarde sécurisée avec backups
- ✅ Validation intégrale

## 📊 Résultats par Langue

### 🇸🇷 Dictionnaire Créole
- **1,846 mots** total
- **358 occurrences** pour "ka" (mot le plus fréquent)
- **156 mots longs** (≥10 caractères)
- **"sèvis-ladministrasyon"** (21 caractères, mot le plus long)

### 🇱🇺 Dictionnaire Luxembourgeois
- Génération automatique depuis **fredxlpy/LuxAlign** (v3) et **fredxlpy/LETZ**
- Support natif des caractères luxembourgeois
- Mots courants : "an", "de", "der", "vun", "ass", "op"
- Attribution obligatoire — voir [CORPUS.md](CORPUS.md)

### N-grams (Prédictions Intelligentes)
- **Créole** : 1,721 prédictions | "ka" → fè, di, vwè | "nou" → ka, yé, fè
- **Luxembourgeois** : Adapté aux patterns linguistiques spécifiques

### Analyse Avancée
- Catégorisation par fréquence (rares, fréquents, très fréquents)
- Top 15 des mots les plus utilisés par langue
- Analyse comparative (delta) entre versions
- Validation automatique avec scoring

## 📱 Intégration Android

Les fichiers générés sont **directement prêts** pour l'app Android :

### Créole
- `../clavier_creole/assets/creole_dict.json`
- `../clavier_creole/assets/creole_ngrams.json`

### Luxembourgeois
- `../clavier_creole/assets/luxemburgish_dict.json`
- `../clavier_creole/assets/luxemburgish_ngrams.json`

## 🔧 Configuration

### Pipeline Créole
- Token Hugging Face (depuis `.env`)
- Dataset `POTOMITAN/PawolKreyol-gfc`
- Fallback sur fichiers locaux si nécessaire

### Pipeline Luxembourgeois
- Datasets `fredxlpy/LuxAlign` (champ `lb`) et `fredxlpy/LETZ` (champ `text`)
- Phrases d'exemple du LOD (`lod_source.exemples_pour_entrainement`), moins
  celles du corpus de traduction du ZLS, qui sert à l'évaluation — voir
  [CORPUS.md](CORPUS.md)
- **Publics : aucun `HF_TOKEN` n'est nécessaire**
- Phrases dédoublonnées toutes sources confondues avant comptage
- `--strict` refuse le repli local et l'absence d'une des trois sources
- Licences et citations : [CORPUS.md](CORPUS.md)

## 📁 Structure

```
Dictionnaires/
├── KreyolComplet.py          # ⭐ PIPELINE CRÉOLE
├── LuxembourgishComplet.py   # ⭐ PIPELINE LUXEMBOURGEOIS
├── generate_cloze.py         # Jeu de phrases à trous (dérive des assets ci-dessus)
├── generate_lod_forms.py     # Formes du LOD absentes du corpus
├── generate_translations.py  # Gloses françaises (LOD)
├── lod_source.py             # Accès partagé au LOD (URL, cache, index)
├── README.md                 # Documentation
├── README_Luxemburgish.md    # Documentation luxembourgeoise
├── requirements.txt          # Dépendances créoles
├── requirements_luxemburgish.txt # Dépendances luxembourgeoises
├── .venv/                    # Environnement virtuel
├── backups/                  # Sauvegardes automatiques
└── archives/                 # Anciens fichiers (historique)
    ├── scripts/              # Anciens scripts Python
    └── docs/                 # Ancienne documentation
```

## 🎯 Avantages du Pipeline Unique

1. **Zéro interaction** - Lancement et oubli
2. **Multi-langues** - Créole et Luxembourgeois
3. **Tout intégré** - Plus de scripts séparés
4. **Automatique** - De A à Z sans intervention
5. **Robuste** - Gestion d'erreurs et validation
6. **Complet** - Statistiques avancées incluses
7. **Sécurisé** - Backups automatiques
8. **Adaptatif** - Support caractères spéciaux par langue

## 🌐 Support Linguistique

### 🇸🇷 Créole Guadeloupéen
- Caractères spéciaux créoles
- Patterns linguistiques créoles
- Vocabulaire traditionnel et moderne

### �🇺 Luxembourgeois (Lëtzebuergesch)
- Caractères : ä, ë, é, ö, ü
- Vocabulaire gouvernemental et officiel
- Patterns de conférences de presse

## �🏆 Performance

### Créole
- **100% de validation** (4/4 tests réussis)
- **+78% de prédictions** vs versions précédentes
- **Temps d'exécution** : ~30 secondes

### Luxembourgeois
- Pipeline optimisé pour transcriptions longues
- Validation adaptée aux mots luxembourgeois
- Extraction efficace depuis dataset Akabi

## 🚀 Installation et Usage

### 1. Environnement virtuel
```bash
python -m venv .venv
.venv\Scripts\Activate.ps1  # Windows
source .venv/bin/activate   # Linux/Mac
```

### 2. Installation des dépendances
```bash
# Pour le créole
pip install -r requirements.txt

# Pour le luxembourgeois
pip install -r requirements_luxemburgish.txt
```

### 3. Exécution
```bash
# Pipeline créole
python KreyolComplet.py

# Pipeline luxembourgeois
python LuxembourgishComplet.py
```

---

*Fait avec ❤️ pour préserver les langues régionales*
*🇸🇷 Kreyòl Gwadloup ka viv! 🇸🇷*
*🇱🇺 Lëtzebuergesch Klavier ass prett! 🇱🇺*