#!/usr/bin/env python3
"""Build a ready-to-install FCL version zip from the Gradle distZip + client jar."""

import json
import os
import re
import shutil
import sys
import tempfile
import urllib.request
import zipfile

VERSION = "Moon-4.1.1-FCL"
ZINK_ID = "18d93f17-ff53-a319-fa61-58709a77bf87"
ASSET_INDEX = {
    "totalSize": 114885064,
    "id": "1.8",
    "sha1": "f6ad102bcaa53b1a58358f16e376d548d44933ec",
    "size": 78494,
    "url": "https://launchermeta.mojang.com/v1/packages/f6ad102bcaa53b1a58358f16e376d548d44933ec/1.8.json",
}
MINECRAFT_ARGS = (
    "--username ${auth_player_name} --version 1.8.9 --gameDir ${game_directory} "
    "--assetsDir ${assets_root} --assetIndex ${assets_index_name} --uuid ${auth_uuid} "
    "--accessToken ${auth_token} --userProperties ${user_properties} --userType ${user_type}"
)
SKIP_PATTERNS = [
    r"^client-4\.1\.1\.jar$",
    r"^lwjgl",
    r"^imgui",
    r"^lombok",
    r"^jna-",
    r"^platform-",
    r"natives",
]
JNA_DOWNLOADS = [
    ("https://repo1.maven.org/maven2/net/java/dev/jna/jna/5.13.0/jna-5.13.0.jar", "jna-5.13.0.jar"),
    ("https://repo1.maven.org/maven2/net/java/dev/jna/platform/3.4.0/platform-3.4.0.jar", "platform-3.4.0.jar"),
]


def download(url, dest):
    if os.path.exists(dest):
        return
    print("downloading", url)
    with urllib.request.urlopen(url, timeout=60) as response, open(dest, "wb") as out:
        shutil.copyfileobj(response, out)


def main():
    if len(sys.argv) != 4:
        raise SystemExit("usage: package_fcl.py <client-dist.zip> <client.jar> <out.zip>")
    dist_zip, client_jar, out_zip = sys.argv[1:4]
    repo_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    work = tempfile.mkdtemp(prefix="moon-fcl-")
    try:
        version_dir = os.path.join(work, "versions", VERSION)
        lib_root = os.path.join(work, "libraries", "moon", "local")
        os.makedirs(version_dir, exist_ok=True)
        os.makedirs(lib_root, exist_ok=True)

        shutil.copy2(client_jar, os.path.join(version_dir, VERSION + ".jar"))
        shutil.copy2(
            os.path.join(repo_root, "client", "src", "main", "resources", "log4j2.xml"),
            os.path.join(version_dir, "log4j2.xml"),
        )

        libs = []
        with zipfile.ZipFile(dist_zip) as zf:
            for name in zf.namelist():
                if "/lib/" not in name or not name.endswith(".jar"):
                    continue
                base = os.path.basename(name)
                if any(re.search(pattern, base) for pattern in SKIP_PATTERNS):
                    continue
                target = os.path.join(work, "tmp-libs", base)
                os.makedirs(os.path.dirname(target), exist_ok=True)
                with zf.open(name) as src, open(target, "wb") as dst:
                    shutil.copyfileobj(src, dst)
                libs.append((base, target))

        jna_dir = os.path.join(work, "jna")
        os.makedirs(jna_dir, exist_ok=True)
        for url, filename in JNA_DOWNLOADS:
            target = os.path.join(jna_dir, filename)
            download(url, target)
            libs.append((filename, target))

        entries = []
        for index, (filename, source) in enumerate(sorted(libs, key=lambda item: item[0])):
            dep = f"dep{index:03d}"
            target_dir = os.path.join(lib_root, dep, "1.0")
            os.makedirs(target_dir, exist_ok=True)
            shutil.copy2(source, os.path.join(target_dir, f"{dep}-1.0.jar"))
            entries.append({"name": f"moon.local:{dep}:1.0"})

        # Marker so FCL detects an LWJGL 2-era version and injects lwjgl-lwjglx.jar
        # (needed for Android IME text input; filtered out of the actual classpath by FCL).
        entries.append({"name": "org.lwjgl.lwjgl:lwjgl:2.9.4-nightly-20150209"})

        version_json = {
            "id": VERSION,
            "type": "release",
            "mainClass": "net.minecraft.client.main.Main",
            "assets": "1.8",
            "assetIndex": ASSET_INDEX,
            "javaVersion": {"component": "jre-legacy", "majorVersion": 25},
            "libraries": entries,
            "jar": VERSION,
            "time": "2026-12-18T00:00:00+08:00",
            "releaseTime": "2026-12-18T00:00:00+08:00",
            "minimumLauncherVersion": 21,
            "complianceLevel": 1,
            "minecraftArguments": MINECRAFT_ARGS,
        }
        with open(os.path.join(version_dir, VERSION + ".json"), "w") as out:
            json.dump(version_json, out, indent=2)

        version_cfg = {
            "usesGlobal": False,
            "javaArgs": "-Dmoon.zink.shadow=true",
            "minecraftArgs": "",
            "maxMemory": 2048,
            "autoMemory": True,
            "serverIp": "",
            "java": "jre25",
            "notCheckGame": False,
            "notRestoreModpack": False,
            "notCheckJVM": False,
            "graphicsBackend": "default",
            "vulkanDriverSystem": False,
            "controller": "00000000",
            "renderer": ZINK_ID,
            "driver": "Turnip",
            "isolateGameDir": True,
            "notCheckMod": False,
            "notCheckVulkan": False,
            "debugLog": False,
        }
        with open(os.path.join(version_dir, "fclversion.cfg"), "w") as out:
            json.dump(version_cfg, out, indent=2)

        os.makedirs(os.path.dirname(os.path.abspath(out_zip)), exist_ok=True)
        with zipfile.ZipFile(out_zip, "w", zipfile.ZIP_DEFLATED, compresslevel=6) as zf:
            for root, dirs, files in os.walk(work):
                if root == work or root.endswith("tmp-libs") or "/tmp-libs/" in root or root.endswith("/jna") or "/jna/" in root:
                    continue
                for filename in files:
                    path = os.path.join(root, filename)
                    zf.write(path, os.path.relpath(path, work))
        print(f"built {out_zip} with {len(entries)} libraries")
    finally:
        shutil.rmtree(work, ignore_errors=True)


if __name__ == "__main__":
    main()
