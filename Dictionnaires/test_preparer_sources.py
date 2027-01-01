#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""python -m unittest test_preparer_sources (sans réseau)."""

import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

# Un faux `python` : hors ligne, il suit CODE_CACHE ; en ligne, il écrit des
# données neuves et suit CODE_SITE.
FAUX_PYTHON = """#!/bin/bash
if [ "$SOURCES_HORS_LIGNE" = 1 ]; then echo "cache $3" >> "$APPELS"; exit "$CODE_CACHE"; fi
echo "site $3" >> "$APPELS"
mkdir -p zls_data; echo neuf > zls_data/f
[ "$CODE_SITE" = 75 ] && echo "❌ LOD est indisponible."
exit "$CODE_SITE"
"""


class PreparerSources(unittest.TestCase):

    def lancer(self, trouvee="", cache=0, site=0):
        with tempfile.TemporaryDirectory() as d:
            d = Path(d)
            for nom in ("bin", "depot", "temp"):
                (d / nom).mkdir()
            faux = d / "bin" / "python"
            faux.write_text(FAUX_PYTHON, encoding="utf-8")
            faux.chmod(0o755)
            shutil.copy(Path(__file__).with_name("preparer_sources.sh"), d / "depot")
            donnees = d / "depot" / "zls_data" / "f"
            if trouvee:
                donnees.parent.mkdir()
                donnees.write_text("ancien\n")
            fichiers = {n: d / n for n in ("GITHUB_ENV", "GITHUB_OUTPUT", "GITHUB_STEP_SUMMARY", "APPELS")}
            for f in fichiers.values():
                f.touch()
            fin = subprocess.run(
                ["bash", str(d / "depot" / "preparer_sources.sh")], capture_output=True, text=True,
                env={"PATH": f"{d / 'bin'}:{os.environ['PATH']}", "HOME": str(d), "RUNNER_TEMP": str(d / "temp"),
                     "CLE_DU_JOUR": "sources-2027-01-02", "CLE_TROUVEE": trouvee,
                     "CODE_CACHE": str(cache), "CODE_SITE": str(site),
                     **{n: str(f) for n, f in fichiers.items()}})
            return {"code": fin.returncode, "journal": fin.stdout,
                    "sorties": fichiers["GITHUB_OUTPUT"].read_text().split(),
                    "hors_ligne": "SOURCES_HORS_LIGNE=1" in fichiers["GITHUB_ENV"].read_text(),
                    "appels": fichiers["APPELS"].read_text().splitlines(),
                    "donnees": donnees.read_text().strip() if donnees.exists() else None}

    def test_le_cache_du_jour_evite_le_reseau(self):
        r = self.lancer("sources-2027-01-02")
        self.assertEqual(["cache 1"], r["appels"])
        self.assertEqual(["depot=false"], r["sorties"])
        self.assertTrue(r["hors_ligne"])
        self.assertEqual("ancien", r["donnees"])

    def test_sans_cache_on_telecharge_et_on_garde(self):
        r = self.lancer()
        self.assertEqual(["site 3"], r["appels"])
        self.assertEqual(["frais=true", "depot=false"], r["sorties"])

    def test_un_nouveau_jour_remplace_l_ancien_cache(self):
        r = self.lancer("sources-2027-01-01")
        self.assertEqual(["site 1"], r["appels"])
        self.assertEqual("neuf", r["donnees"])
        self.assertIn("frais=true", r["sorties"])

    def test_en_panne_l_ancien_cache_revient_en_entier(self):
        for panne in (75, 124, 137):
            r = self.lancer("sources-2027-01-01", site=panne)
            self.assertEqual(["site 1", "cache 1"], r["appels"])
            self.assertEqual(["depot=false"], r["sorties"])
            self.assertEqual("ancien", r["donnees"])
            self.assertIn("sources du 2027-01-01", r["journal"])

    def test_en_panne_sans_cache_on_prend_le_depot(self):
        r = self.lancer(site=75)
        self.assertEqual(0, r["code"])
        self.assertEqual(["depot=true"], r["sorties"])
        self.assertFalse(r["hors_ligne"])
        self.assertIn("::warning title=Données du dépôt::❌ LOD est indisponible.", r["journal"])

    def test_un_cache_du_jour_incomplet_se_retelecharge(self):
        r = self.lancer("sources-2027-01-02", cache=75)
        self.assertEqual(["cache 1", "site 1"], r["appels"])
        self.assertEqual("neuf", r["donnees"])

    def test_une_faute_de_programme_arrete_le_build(self):
        for cas in (self.lancer(site=1), self.lancer("sources-2027-01-02", cache=1)):
            self.assertEqual(1, cas["code"])
            self.assertEqual([], cas["sorties"])


if __name__ == "__main__":
    unittest.main()
