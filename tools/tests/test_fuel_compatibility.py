import json
from pathlib import Path
import unittest


DATA = Path(__file__).parents[2] / "src/main/resources/data"


class PropulsionFuelResourceTest(unittest.TestCase):
    def test_reciprocal_profiles_preserve_relative_thrust_and_consumption(self):
        directory = DATA / "astronautics/astronautics/fuels"
        baseline = json.loads((directory / "kerosene.json").read_text())
        base_consumption = baseline["fuel_consumption"] / baseline["efficiency"]
        for source in directory.glob("*.json"):
            fuel = json.loads(source.read_text())
            compatible = json.loads((DATA / "createpropulsion/thruster_fuels/astronautics" / source.name).read_text())
            self.assertEqual(fuel["fluid"], compatible["fluid"])
            self.assertAlmostEqual(fuel["thrust_multiplier"] / baseline["thrust_multiplier"],
                                   compatible["thrust_multiplier"], places=7)
            self.assertAlmostEqual(fuel["fuel_consumption"] / fuel["efficiency"] / base_consumption,
                                   compatible["consumption_multiplier"], places=7)

    def test_common_fuel_tag_contains_every_builtin_fluid_fuel(self):
        tag = json.loads((DATA / "c/tags/fluid/fuel.json").read_text())
        self.assertFalse(tag["replace"])
        for source in (DATA / "astronautics/astronautics/fuels").glob("*.json"):
            self.assertIn(json.loads(source.read_text())["fluid"], tag["values"])


if __name__ == "__main__":
    unittest.main()
