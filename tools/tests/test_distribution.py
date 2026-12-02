import json
from pathlib import Path
import tomllib
import unittest
import zipfile

ROOT = Path(__file__).resolve().parents[2]


class DistributionTest(unittest.TestCase):
    def test_addon_only_jar(self):
        jars = list((ROOT / "build/release").glob("*.jar"))
        self.assertEqual(1, len(jars), "Run stageRelease first")
        with zipfile.ZipFile(jars[0]) as jar:
            names = jar.namelist()
            self.assertFalse(any(n.endswith(".jar") for n in names))
            classes = [n for n in names if n.endswith(".class")]
            self.assertTrue(classes)
            self.assertTrue(all(n.startswith("dev/jammersmurph/astronauticscompat/") for n in classes))
            self.assertIn("LICENSE.md", names)
            self.assertIn("NOTICE.md", names)
            self.assertFalse(any(n.startswith("assets/astronautics/") for n in names))
            metadata = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
            self.assertEqual(["astronautics_compat"], [m["modId"] for m in metadata["mods"]])
            dep = next(d for d in metadata["dependencies"]["astronautics_compat"] if d["modId"] == "astronautics")
            self.assertEqual("[0.3]", dep["versionRange"])

    def test_json(self):
        for path in (ROOT / "src/main/resources").rglob("*.json"):
            with self.subTest(path=path):
                json.loads(path.read_text())

    def test_welcome_disabled(self):
        root = json.loads((ROOT / "src/main/resources/data/astronautics/advancement/root.json").read_text())
        self.assertFalse(root["display"]["show_toast"])
        self.assertFalse(root["display"]["announce_to_chat"])
        self.assertTrue(all(c["trigger"] == "minecraft:impossible" for c in root["criteria"].values()))

    def test_mixins_have_sources(self):
        config = json.loads((ROOT / "src/main/resources/astronautics_compat.mixins.json").read_text())
        for name in config["mixins"] + config["client"]:
            self.assertTrue((ROOT / "src/main/java" / config["package"].replace(".", "/") / f"{name}.java").exists())


if __name__ == "__main__":
    unittest.main()
