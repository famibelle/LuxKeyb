#!/bin/bash
# bash magazine/cartes.sh <dossier de sortie> Mot:WUERTPLAZ[,Autre:KRAIZWUERT]
# Dessine des cartes avec le code de l'application et dit leur rareté et leur lieu. Compter quelques minutes la première fois.
set -e; cd "$(dirname "$0")/.."; mkdir -p "$1"; D=$(realpath "$1"); T=android_keyboard/app/src/test/java/com/example/kreyolkeyboard/carnet/CartesDuNumeroTest.kt
trap 'rm -f "$PWD/$T"' EXIT; cp magazine/CartesDuNumeroTest.kt $T; J=$(mktemp)
# Le miroir évite les refus « 429 » de Maven Central ; --rerun, sinon Gradle répond de mémoire sans rien dessiner.
(cd android_keyboard && ANDROID_HOME=${ANDROID_HOME:-/opt/android-sdk} MAGAZINE_CARTES=$D MAGAZINE_MOTS=$2 ./gradlew -I ../magazine/miroir.gradle :app:testDebugUnitTest --rerun --tests '*CartesDuNumeroTest*' -i --max-workers=2 --console=plain > $J 2>&1) || { grep -E "429|What went|Could not|e: file" $J | head; echo "journal : $J"; exit 1; }
grep -E "^ *CARTE" $J; ls "$D"
