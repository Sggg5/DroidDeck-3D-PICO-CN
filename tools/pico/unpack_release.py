"""Takes the parts this checkout does not build on Windows from the official release APK.

The PICO build changes Kotlin only. Everything built in Docker, with the NDK or with Rust (the compositor, the
guest's helper libraries, the store engines) is therefore the release's own, from the commit this branch starts at.
The APK is only read; nothing in it is changed.

    python -I tools/pico/unpack_release.py DroidDeck-0.8.0085.apk
"""
import hashlib
from pathlib import Path, PurePosixPath
import shutil
import sys
from zipfile import ZipFile

RELEASE_SHA256 = '7bf00c4b61d59dd064e8dc4fc95e0e7c1f5f247d87694dca6154bbf014d65b42'
TARGET = Path(__file__).resolve().parents[2] / '.pico-release'
# These come with the app's own dependencies (AARs) on every build.
FROM_DEPENDENCIES = {'libimage_processing_util_jni.so', 'libsurface_util_jni.so',
                     'libjingle_peerconnection_so.so', 'libopenxr_loader.so', 'libspake2.so',
                     'libzstd-jni-1.5.7-4.so'}


def main():
    apk = Path(sys.argv[1])
    digest = hashlib.sha256(apk.read_bytes()).hexdigest()
    if digest != RELEASE_SHA256:
        raise SystemExit(f'{apk} is not the 0.8.0085 release: {digest}')
    if TARGET.exists():
        shutil.rmtree(TARGET)
    count = 0
    with ZipFile(apk) as archive:
        for entry in archive.infolist():
            name = PurePosixPath(entry.filename)
            if entry.is_dir() or '..' in name.parts or name.is_absolute():
                continue
            if name.parts[0] == 'assets' and name.parts[1] != 'dexopt':
                target = TARGET / name
            elif name.parts[0] == 'lib' and name.name not in FROM_DEPENDENCIES:
                target = TARGET.joinpath('jniLibs', *name.parts[1:])
            else:
                continue
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(archive.read(entry))
            count += 1
    (TARGET / 'release.sha256').write_text(digest + '\n')
    print(f'{count} files in {TARGET}')


if __name__ == '__main__':
    main()
