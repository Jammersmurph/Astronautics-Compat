import hashlib
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
import zipfile
from unittest.mock import patch

SPEC = importlib.util.spec_from_file_location("sandbox", Path(__file__).resolve().parents[1] / "sandbox.py")
sandbox = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(sandbox)


def jar(path, mod, version="0.3"):
    path.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(path, "w") as archive:
        archive.writestr("META-INF/neoforge.mods.toml",
                         f'[[mods]]\nmodId="{mod}"\nversion="{version}"\n')
    return path


class SandboxTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.source = self.root / "instances" / "Production" / "minecraft"
        self.official = jar(self.source / "mods/astronautics-0.3.jar", "astronautics")
        self.addon = jar(self.root / "addon.jar", "astronautics_compat", "0.1.0")
        (self.source.parent / "mmc-pack.json").write_text("{}")
        self.target = self.root / "sandbox"

    def prepare(self):
        checksum = hashlib.sha1(self.official.read_bytes()).hexdigest()
        with patch.object(sandbox, "OFFICIAL_SHA1", checksum):
            sandbox.prepare(self.source, self.addon, self.target, Path("/jdk"))

    def test_keeps_official_and_adds_addon_without_copying_worlds(self):
        jar(self.source / "mods/updater.jar", "packupdater")
        (self.source / "saves/Production").mkdir(parents=True)
        before = self.official.read_bytes()
        self.prepare()
        mods = self.target / "minecraft/mods"
        self.assertEqual(before, (mods / self.official.name).read_bytes())
        self.assertEqual({"astronautics_compat"}, sandbox.mod_ids(mods / self.addon.name))
        self.assertFalse((mods / "updater.jar").exists())
        self.assertFalse((self.target / "minecraft/saves").exists())
        self.assertEqual(before, self.official.read_bytes())
        self.assertFalse((self.source / "mods" / self.addon.name).exists())

    def test_rejects_modified_official(self):
        with self.assertRaisesRegex(ValueError, "unmodified official"):
            sandbox.prepare(self.source, self.addon, self.target, Path("/jdk"))

    def test_preserves_local_changes(self):
        self.prepare()
        path = self.target / "minecraft/mods" / self.addon.name
        path.write_bytes(b"local edits")
        with self.assertRaisesRegex(ValueError, "modified sandbox"):
            self.prepare()
        self.assertEqual(b"local edits", path.read_bytes())

    def test_does_not_replace_other_prism_instance(self):
        other = self.source.parent.parent / "Astronautics-compat-dev"
        other.mkdir()
        with self.assertRaisesRegex(ValueError, "Prism instance"):
            self.prepare()
        self.assertTrue(other.is_dir())

    def test_rejects_overlapping_directories(self):
        with self.assertRaisesRegex(ValueError, "overlap"):
            sandbox.prepare(self.source, self.addon, self.source / "child", Path("/jdk"))
