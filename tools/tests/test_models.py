import json
from pathlib import Path
import unittest


MODELS = Path(__file__).parents[2] / "src/main/resources/assets/astronautics/models/block"


class OxygenMachineModelTest(unittest.TestCase):
    def test_both_models_leave_clearance_for_the_rotating_bottom_shaft(self):
        for name, height in (
                ("oxygen_compressor", 1),
                ("oxygen_distributor", 1.5),
                ("oxygen_distributor_powered", 1.5)):
            model = json.loads((MODELS / f"{name}.json").read_text())
            # A rotating 4x4 shaft needs almost 6x6 clearance at 45 degrees.
            for x in (5.2, 8, 10.8):
                for z in (5.2, 8, 10.8):
                    for element in model["elements"]:
                        if element.get("rotation", {}).get("angle", 0) != 0:
                            continue
                        lo, hi = element["from"], element["to"]
                        obstructs = lo[0] < x < hi[0] and lo[1] < height < hi[1] and lo[2] < z < hi[2]
                        self.assertFalse(obstructs, f"{name} blocks the bottom shaft at {x}, {height}, {z}")

    def test_blockbench_groups_reference_every_element_once(self):
        def children(group):
            for child in group["children"]:
                if isinstance(child, int):
                    yield child
                else:
                    yield from children(child)

        for name in ("oxygen_compressor", "oxygen_distributor", "oxygen_distributor_powered"):
            model = json.loads((MODELS / f"{name}.json").read_text())
            indexes = [index for group in model["groups"] for index in children(group)]
            self.assertEqual(list(range(len(model["elements"]))), sorted(indexes), name)


if __name__ == "__main__":
    unittest.main()
