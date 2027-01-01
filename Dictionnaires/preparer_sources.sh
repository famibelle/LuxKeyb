#!/usr/bin/env bash
# Réunit les sources du dictionnaire avant le build, le moins de réseau possible :
#
#   1. le cache du jour, s'il existe : rien n'est téléchargé ;
#   2. sinon les sites, une fois par jour ;
#   3. si un site est en panne, le dernier cache, en entier ;
#   4. sans cache, les données suivies en git (rien n'est régénéré).
#
# Les sources viennent toujours toutes du même endroit : un LOD neuf avec un
# ZLS ancien donnerait des fichiers qui ne se correspondent plus.
#
# Entrées : CLE_DU_JOUR, la clé de cache voulue aujourd'hui (sources-AAAA-MM-JJ),
# et CLE_TROUVEE, celle que GitHub a restaurée (vide s'il n'y en a aucune).
# Sorties : depot=true|false, et frais=true quand le cache est à enregistrer.
set -euo pipefail
cd "$(dirname "$0")"

# Les mêmes dossiers que dans build-apk.yml (étapes « Cache des sources »).
DOSSIERS=(luxemburgish_data/lod zls_data "${HF_HOME:-$HOME/.cache/huggingface}")
ANCIEN="$RUNNER_TEMP/sources_anciennes"
JOURNAL="$RUNNER_TEMP/sources.log"
CODE=0

precharger() {
  CODE=0
  # 20 minutes au plus : un site qui traîne sans échouer est en panne.
  timeout --kill-after=30 1200 python precharger_sources.py "$@" 2>&1 | tee "$JOURNAL" || CODE=${PIPESTATUS[0]}
  case "$CODE" in
    0|75|124|137) ;;
    *)
      echo "::error::Le préchargement des sources a échoué (code $CODE) : ce n'est pas une panne, voir l'erreur ci-dessus."
      exit 1
      ;;
  esac
}

verifier_cache() {
  SOURCES_HORS_LIGNE=1 HF_HUB_OFFLINE=1 HF_DATASETS_OFFLINE=1 precharger --essais 1
}

mettre_de_cote() {
  mkdir -p "$ANCIEN"
  for i in "${!DOSSIERS[@]}"; do
    if [ -e "${DOSSIERS[$i]}" ]; then mv "${DOSSIERS[$i]}" "$ANCIEN/$i"; fi
  done
}

remettre() {
  for i in "${!DOSSIERS[@]}"; do
    rm -rf "${DOSSIERS[$i]}"
    if [ -e "$ANCIEN/$i" ]; then
      mkdir -p "$(dirname "${DOSSIERS[$i]}")"
      mv "$ANCIEN/$i" "${DOSSIERS[$i]}"
    fi
  done
}

# Tout est là : la suite du build ne retourne plus sur le réseau.
regenerer() {
  printf '%s\n' SOURCES_HORS_LIGNE=1 HF_HUB_OFFLINE=1 HF_DATASETS_OFFLINE=1 >> "$GITHUB_ENV"
  echo "depot=false" >> "$GITHUB_OUTPUT"
  echo "$1" >> "$GITHUB_STEP_SUMMARY"
  exit 0
}

DATE="${CLE_TROUVEE#sources-}"

if [ -n "$CLE_TROUVEE" ] && [ "$CLE_TROUVEE" = "$CLE_DU_JOUR" ]; then
  verifier_cache
  if [ "$CODE" = 0 ]; then
    echo "::notice title=Sources en cache::Sources déjà téléchargées aujourd'hui ($DATE)."
    regenerer "Sources déjà téléchargées aujourd'hui ($DATE)."
  fi
  # Une source ajoutée depuis ce matin, par exemple : on télécharge tout.
  echo "⚠️  Le cache du jour est incomplet."
fi

ESSAIS=3
if [ -n "$CLE_TROUVEE" ]; then
  # Un cache peut servir de secours : inutile d'insister.
  ESSAIS=1
  mettre_de_cote
fi

precharger --essais "$ESSAIS"
if [ "$CODE" = 0 ]; then
  echo "frais=true" >> "$GITHUB_OUTPUT"
  regenerer "Sources téléchargées aujourd'hui."
fi
RAISON=$(grep '^❌' "$JOURNAL" | tail -1 || true)
RAISON="${RAISON:-❌ Les sources ne répondent pas en 20 minutes.}"

if [ -n "$CLE_TROUVEE" ]; then
  remettre
  verifier_cache
  if [ "$CODE" = 0 ]; then
    MESSAGE="$RAISON Construit avec les sources du $DATE, gardées en cache."
    echo "::warning title=Sources du $DATE::$MESSAGE"
    regenerer "$MESSAGE"
  fi
fi

MESSAGE="$RAISON Construit avec les données du dépôt : rien n'est régénéré, le banc de frappes est sauté."
echo "depot=true" >> "$GITHUB_OUTPUT"
echo "::warning title=Données du dépôt::$MESSAGE"
echo "$MESSAGE" >> "$GITHUB_STEP_SUMMARY"
