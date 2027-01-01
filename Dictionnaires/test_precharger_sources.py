#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""python -m unittest test_precharger_sources (sans réseau)."""

import tempfile
import unittest
import urllib.error
import zipfile
from pathlib import Path
from unittest import mock

import zls_source
from precharger_sources import precharger


class Precharger(unittest.TestCase):

    def test_tout_repond(self):
        self.assertIsNone(precharger([("a", lambda: 1), ("b", lambda: 2)], pause=0))

    def test_une_panne_passagere_est_rattrapee(self):
        appels = mock.Mock(side_effect=[ConnectionResetError(), TimeoutError(), b"xml"])
        self.assertIsNone(precharger([("a", appels)], pause=0))
        self.assertEqual(3, appels.call_count)

    def test_une_panne_est_nommee_et_arrete_la(self):
        for panne in (urllib.error.URLError("coupé"), TimeoutError(), ValueError("page de maintenance"),
                      zipfile.BadZipFile(), RuntimeError("aucune archive")):
            suivante = mock.Mock()
            manque = precharger([("a", mock.Mock(side_effect=panne)), ("b", suivante)], pause=0)
            self.assertEqual(("a", panne), manque)
            suivante.assert_not_called()

    def test_une_faute_de_programme_ne_passe_pas_pour_une_panne(self):
        with self.assertRaises(NameError):
            precharger([("a", mock.Mock(side_effect=NameError("x")))], pause=0)

    def test_le_zls_relit_son_cache_si_le_site_tombe_ensuite(self):
        with tempfile.TemporaryDirectory() as d, \
                mock.patch.object(zls_source, "DOSSIER_CACHE", Path(d)), \
                mock.patch("urllib.request.urlopen", side_effect=urllib.error.URLError("coupé")):
            with self.assertRaises(urllib.error.URLError):
                zls_source.telecharger()
            cache = Path(d) / "lu-fr-de-en-20270101.zip"
            cache.touch()
            self.assertEqual(cache, zls_source.telecharger())


if __name__ == "__main__":
    unittest.main()
