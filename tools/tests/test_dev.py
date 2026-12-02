import importlib.util
from pathlib import Path
import tempfile
import unittest
import zipfile

spec = importlib.util.spec_from_file_location("dev", Path(__file__).parents[1] / "dev.py")
dev = importlib.util.module_from_spec(spec)
spec.loader.exec_module(dev)


def jar(path, mod_id):
    with zipfile.ZipFile(path, "w") as archive:
        archive.writestr("META-INF/neoforge.mods.toml", f'[[mods]]\nmodId="{mod_id}"\nversion="1.0"\n')


class SandboxTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.source = self.root / "original"
        self.target = self.root / "sandbox"
        (self.source / "mods").mkdir(parents=True)
        jar(self.source / "mods/other.jar", "other")
        # Identify the mod from metadata, not just its filename.
        jar(self.source / "mods/renamed-old-mod.jar", "astronautics")

    def test_excludes_old_mod_and_worlds_without_touching_original(self):
        (self.source / "saves/world").mkdir(parents=True)
        (self.source / "saves/world/level.dat").write_bytes(b"world")
        dev.prepare(self.source, self.target)
        self.assertEqual(["other.jar"], [p.name for p in (self.target / "mods").glob("*.jar")])
        self.assertFalse((self.target / "saves").exists())
        self.assertTrue((self.source / "mods/renamed-old-mod.jar").exists())

    def test_preserves_local_configuration_and_unmanaged_mods(self):
        (self.source / "config").mkdir()
        (self.source / "config/example.toml").write_text("original")
        dev.prepare(self.source, self.target)
        (self.target / "config/example.toml").write_text("local")
        jar(self.target / "mods/added.jar", "added")
        dev.prepare(self.source, self.target)
        self.assertEqual("local", (self.target / "config/example.toml").read_text())
        self.assertTrue((self.target / "mods/added.jar").exists())
        self.assertEqual("original", (self.source / "config/example.toml").read_text())

    def test_removes_only_unmodified_stale_managed_mods(self):
        dev.prepare(self.source, self.target)
        (self.source / "mods/other.jar").unlink()
        dev.prepare(self.source, self.target)
        self.assertFalse((self.target / "mods/other.jar").exists())

    def test_rejects_modified_managed_mod(self):
        dev.prepare(self.source, self.target)
        jar(self.target / "mods/other.jar", "modified")
        with self.assertRaises(ValueError):
            dev.prepare(self.source, self.target)

    def test_refuses_overlapping_directories(self):
        with self.assertRaises(ValueError):
            dev.prepare(self.source, self.source / "sandbox")
        with self.assertRaises(ValueError):
            dev.prepare(self.source, self.root)

    def test_installs_and_replaces_only_the_managed_build(self):
        dev.prepare(self.source, self.target)
        first = self.root / "astronautics-first.jar"
        second = self.root / "astronautics-second.jar"
        jar(first, "astronautics")
        jar(second, "astronautics")
        dev.install(first, self.target)
        dev.install(second, self.target)
        self.assertFalse((self.target / "mods" / first.name).exists())
        self.assertTrue((self.target / "mods" / second.name).exists())
        self.assertTrue((self.target / "mods/other.jar").exists())

    def test_refuses_to_install_non_astronautics_jar(self):
        dev.prepare(self.source, self.target)
        with self.assertRaises(ValueError):
            dev.install(self.source / "mods/other.jar", self.target)


if __name__ == "__main__":
    unittest.main()
