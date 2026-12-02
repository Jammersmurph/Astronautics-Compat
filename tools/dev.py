#!/usr/bin/env python3
"""Prepare an isolated modpack sandbox. Never modifies the source instance."""

import argparse
import configparser
import hashlib
import json
from pathlib import Path
import shutil
import tomllib
import zipfile


PACK_DIRECTORIES = (
    "config", "defaultconfigs", "kubejs", "coremods", "moonlight-global-datapacks",
    "resourcepacks", "shaderpacks", "fancymenu_data",
)
PACK_FILES = ("options.txt",)
PACK_MANIFEST = ".astronautics-pack.json"
BUILD_MANIFEST = ".astronautics-build.json"
EXCLUDED_MOD_IDS = frozenset({"astronautics", "packupdater"})


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def mod_ids(path):
    with zipfile.ZipFile(path) as archive:
        for metadata in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
            if metadata in archive.namelist():
                data = tomllib.loads(archive.read(metadata).decode("utf-8"))
                return {mod["modId"] for mod in data.get("mods", [])}
    return set()


def read_manifest(path):
    return json.loads(path.read_text()) if path.exists() else {}


def safe_name(name):
    if Path(name).name != name or not name.endswith(".jar"):
        raise ValueError(f"Unsafe mod filename in local manifest: {name}")
    return name


def prepare(source, target):
    source, target = source.resolve(), target.resolve()
    if source == target or source in target.parents or target in source.parents:
        raise ValueError("Source and sandbox must be separate, non-overlapping directories")
    if not (source / "mods").is_dir():
        raise ValueError(f"Not a Minecraft instance: {source} (missing mods/)")

    source_mods = {}
    excluded = []
    excluded_astronautics = []
    for path in sorted((source / "mods").glob("*.jar")):
        ids = mod_ids(path)
        if ids & EXCLUDED_MOD_IDS:
            excluded.append(path.name)
            if "astronautics" in ids:
                excluded_astronautics.append(path.name)
        else:
            source_mods[path.name] = path

    target.mkdir(parents=True, exist_ok=True)
    mods = target / "mods"
    mods.mkdir(exist_ok=True)
    previous = read_manifest(target / PACK_MANIFEST).get("mods", {})
    build = read_manifest(target / BUILD_MANIFEST).get("name")
    # Only remove pack jars managed by our previous snapshot, never user additions.
    for name, old_hash in previous.items():
        safe_name(name)
        path = mods / name
        if name not in source_mods and path.exists():
            if digest(path) != old_hash:
                raise ValueError(f"Locally modified stale mod; move it aside before preparing: {path}")
            path.unlink()

    hashes = {}
    for name, path in source_mods.items():
        if name == build:
            raise ValueError(f"Source pack conflicts with the managed development build: {name}")
        destination = mods / name
        hashes[name] = digest(path)
        if destination.exists() and digest(destination) != hashes[name]:
            if name not in previous or digest(destination) != previous[name]:
                raise ValueError(f"Refusing to overwrite a locally modified mod: {destination}")
        if not destination.exists() or digest(destination) != hashes[name]:
            shutil.copy2(path, destination)

    # Seed configuration once; subsequent launches preserve local test settings.
    # No saves, server lists, or launcher/updater state are copied.
    for directory in PACK_DIRECTORIES:
        root = source / directory
        if root.is_dir():
            for path in root.rglob("*"):
                if path.is_file():
                    destination = target / directory / path.relative_to(root)
                    if not destination.exists():
                        destination.parent.mkdir(parents=True, exist_ok=True)
                        shutil.copy2(path, destination)
    for name in PACK_FILES:
        if (source / name).is_file() and not (target / name).exists():
            shutil.copy2(source / name, target / name)

    (target / PACK_MANIFEST).write_text(json.dumps({
        "mods": hashes, "excluded_mods": excluded,
        "excluded_astronautics": excluded_astronautics,
    }, indent=2) + "\n")
    print(f"Prepared {len(hashes)} pack jars in {target}")
    print(f"Excluded old Astronautics / production updater jars: {', '.join(excluded) or '(none)'}")


def install(jar, target):
    jar, target = jar.resolve(), target.resolve()
    if "astronautics" not in mod_ids(jar):
        raise ValueError(f"Not an Astronautics mod jar: {jar}")
    if not (target / PACK_MANIFEST).is_file():
        raise ValueError("Prepare the sandbox before installing the development build")
    mods = target / "mods"
    previous = read_manifest(target / BUILD_MANIFEST)
    old_name = previous.get("name")
    for path in mods.glob("*.jar"):
        if "astronautics" in mod_ids(path) and path.name != old_name:
            raise ValueError(f"Unmanaged Astronautics jar in sandbox; move it aside: {path}")
    if old_name:
        old = mods / safe_name(old_name)
        if old.exists() and digest(old) != previous["sha256"]:
            raise ValueError(f"Refusing to replace a modified development build: {old}")
    destination = mods / jar.name
    if destination.exists() and destination.name != old_name:
        raise ValueError(f"Refusing to overwrite an unmanaged file: {destination}")
    shutil.copy2(jar, destination)
    if old_name and old_name != jar.name:
        (mods / old_name).unlink(missing_ok=True)
    (target / BUILD_MANIFEST).write_text(json.dumps({
        "name": jar.name, "sha256": digest(destination),
    }, indent=2) + "\n")
    print(f"Installed {jar.name}; original Prism instance unchanged")


def prepare_prism(source, target, instance, java_home):
    """Expose the sandbox as a separate Prism instance, without copying accounts."""
    source, target, instance = source.resolve(), target.resolve(), instance.resolve()
    metadata = source.parent / "mmc-pack.json"
    if not metadata.is_file():
        raise ValueError("Production-mode testing requires a Prism source instance (missing mmc-pack.json)")
    if not (target / BUILD_MANIFEST).is_file():
        raise ValueError("Install the development build before preparing Prism")
    if target == instance or target in instance.parents or instance in target.parents:
        raise ValueError("Prism instance and game sandbox must be separate directories")
    if not (java_home / "bin/java").is_file():
        raise ValueError(f"Missing Java executable in {java_home}")

    instance_id = "Astronautics-local-dev"
    link = source.parent.parent / instance_id
    if link.exists() or link.is_symlink():
        if not link.is_symlink() or link.resolve() != instance:
            raise ValueError(f"Refusing to overwrite another Prism instance: {link}")
    marker = instance / ".astronautics-prism.json"
    if instance.exists() and not marker.is_file():
        raise ValueError(f"Refusing to overwrite an unmanaged Prism instance: {instance}")
    game = instance / "minecraft"
    if game.exists() or game.is_symlink():
        if not game.is_symlink() or game.resolve() != target:
            raise ValueError(f"Refusing to overwrite the Prism game directory: {game}")

    instance.mkdir(parents=True, exist_ok=True)
    marker.write_text(json.dumps({"instance_id": instance_id}) + "\n")
    shutil.copy2(metadata, instance / "mmc-pack.json")
    # Do not inherit production pre-launch commands, pack management, or account data.
    config = configparser.ConfigParser()
    config.optionxform = str
    config["General"] = {
        "ConfigVersion": "1.3",
        "InstanceType": "OneSix",
        "name": "Astronautics Local Development",
        "ManagedPack": "false",
        "OverrideJavaLocation": "true",
        "JavaPath": str(java_home / "bin/java"),
        "OverrideMemory": "true",
        "MinMemAlloc": "1024",
        "MaxMemAlloc": "6144",
        "OverrideJavaArgs": "true",
        "JvmArgs": "-Dpackupdater.skip=true",
        "OverrideCommands": "true",
        "PreLaunchCommand": "",
        "WrapperCommand": "",
        "PostExitCommand": "",
    }
    with (instance / "instance.cfg").open("w") as stream:
        config.write(stream, space_around_delimiters=False)
    if not game.is_symlink():
        game.symlink_to(target, target_is_directory=True)
    if not link.is_symlink():
        link.symlink_to(instance, target_is_directory=True)
    (instance / ".instance-id").write_text(instance_id + "\n")
    print(f"Prepared Prism instance {instance_id}: {link} -> {instance}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    staging = commands.add_parser("prepare")
    staging.add_argument("--source", type=Path, required=True)
    staging.add_argument("--target", type=Path, required=True)
    installation = commands.add_parser("install")
    installation.add_argument("--jar", type=Path, required=True)
    installation.add_argument("--target", type=Path, required=True)
    prism = commands.add_parser("prism")
    prism.add_argument("--source", type=Path, required=True)
    prism.add_argument("--target", type=Path, required=True)
    prism.add_argument("--instance", type=Path, required=True)
    prism.add_argument("--java-home", type=Path, required=True)
    args = parser.parse_args()
    try:
        if args.command == "prepare":
            prepare(args.source, args.target)
        elif args.command == "install":
            install(args.jar, args.target)
        else:
            prepare_prism(args.source, args.target, args.instance, args.java_home)
    except (ValueError, OSError, zipfile.BadZipFile) as error:
        parser.exit(1, f"{error}\n")


if __name__ == "__main__":
    main()
