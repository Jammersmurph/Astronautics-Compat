#!/usr/bin/env python3
"""Stage an isolated official-mod-plus-addon Prism instance; never modify the source pack."""
import argparse
import configparser
import hashlib
import json
from pathlib import Path
import shutil
import tomllib
import zipfile

OFFICIAL_SHA1 = "19c55ad96698518448627f2c11e76eb518fe42ff"


def mod_ids(path):
    with zipfile.ZipFile(path) as jar:
        for name in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
            if name in jar.namelist():
                return {m["modId"] for m in tomllib.loads(jar.read(name).decode()).get("mods", [])}
    return set()


def digest(path, algorithm="sha256"):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, algorithm).hexdigest()


def prepare(source, jar, root, java_home):
    source, jar, root = source.resolve(), jar.resolve(), root.resolve()
    if source == root or source in root.parents or root in source.parents:
        raise ValueError("Source pack and sandbox must not overlap")
    if mod_ids(jar) != {"astronautics_compat"}:
        raise ValueError("Expected an addon-only JAR")
    entries = {}
    official = []
    for path in sorted((source / "mods").glob("*.jar")):
        ids = mod_ids(path)
        if ids & {"packupdater", "astronautics_compat"}:
            continue
        if "astronautics" in ids:
            if digest(path, "sha1") != OFFICIAL_SHA1:
                raise ValueError(f"Expected unmodified official Astronautics 0.3: {path}")
            official.append(path)
        entries[path.name] = path
    if len(official) != 1:
        raise ValueError("Source must contain exactly one official Astronautics 0.3 JAR")
    entries[jar.name] = jar
    game = root / "minecraft"
    mods = game / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    marker = root / ".compat-sandbox.json"
    previous = json.loads(marker.read_text()) if marker.exists() else {}
    hashes = {name: digest(path) for name, path in entries.items()}
    for name, old in previous.items():
        if Path(name).name != name or not name.endswith(".jar"):
            raise ValueError("Unsafe managed filename")
        dest = mods / name
        if dest.exists() and digest(dest) != old and digest(dest) != hashes.get(name):
            raise ValueError(f"Refusing to overwrite modified sandbox file: {dest}")
    for name, path in entries.items():
        dest = mods / name
        if dest.exists() and digest(dest) != hashes[name] and name not in previous:
            raise ValueError(f"Refusing to overwrite unmanaged sandbox file: {dest}")
        if not dest.exists() or digest(dest) != hashes[name]:
            shutil.copy2(path, dest)
    for name in previous.keys() - entries.keys():
        (mods / name).unlink(missing_ok=True)
    marker.write_text(json.dumps(hashes, indent=2) + "\n")
    for name in ("config", "defaultconfigs", "kubejs", "coremods", "resourcepacks",
                 "shaderpacks", "fancymenu_data", "moonlight-global-datapacks"):
        if (source / name).is_dir():
            for path in (source / name).rglob("*"):
                if path.is_file():
                    dest = game / name / path.relative_to(source / name)
                    if not dest.exists():
                        dest.parent.mkdir(parents=True, exist_ok=True)
                        shutil.copy2(path, dest)
    if not (game / "options.txt").exists() and (source / "options.txt").exists():
        shutil.copy2(source / "options.txt", game / "options.txt")
    # Deliberately don't copy worlds, account data, or production prelaunch hooks.
    shutil.copy2(source.parent / "mmc-pack.json", root / "mmc-pack.json")
    config = configparser.ConfigParser()
    config.optionxform = str
    config["General"] = {
        "ConfigVersion": "1.3", "InstanceType": "OneSix", "name": "Astronautics Compat Development",
        "ManagedPack": "false", "OverrideJavaLocation": "true", "JavaPath": str(java_home / "bin/java"),
        "OverrideMemory": "true", "MinMemAlloc": "1024", "MaxMemAlloc": "6144",
        "OverrideJavaArgs": "true", "JvmArgs": "-Dpackupdater.skip=true",
        "OverrideCommands": "true", "PreLaunchCommand": "", "WrapperCommand": "", "PostExitCommand": "",
    }
    with (root / "instance.cfg").open("w") as stream:
        config.write(stream, space_around_delimiters=False)
    link = source.parent.parent / "Astronautics-compat-dev"
    if link.exists() or link.is_symlink():
        if not link.is_symlink() or link.resolve() != root:
            raise ValueError(f"Refusing to overwrite Prism instance: {link}")
    else:
        link.symlink_to(root, target_is_directory=True)
    print(f"Prepared {len(entries)} JARs: official Astronautics 0.3 + addon; source untouched")
    print("Launch: prismlauncher --launch Astronautics-compat-dev --offline Dev")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    parser.add_argument("--jar", type=Path, default=Path("build/libs/astronautics-compat-0.1.0.jar"))
    parser.add_argument("--target", type=Path, default=Path("run/prism-instance"))
    parser.add_argument("--java-home", type=Path, default=Path("/usr/lib/jvm/java-21-openjdk"))
    args = parser.parse_args()
    prepare(args.source, args.jar, args.target, args.java_home)
