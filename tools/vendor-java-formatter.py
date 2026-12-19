"""Refresh the self-hosted Open Java Format browser release and license."""
from hashlib import sha256
from io import BytesIO
from pathlib import Path
from urllib.request import urlopen
from zipfile import ZipFile

version = "21.2.0"
digest = "0d9a4734a0681c8646f545bdc6fa6294d9c8a34f51e5c769a7805d44a672bc85"
dest = Path(__file__).resolve().parents[1] / "src/main/resources/src/assets/java-formatter" / version
release = f"https://github.com/openjavaformat/open-java-format/releases/download/{version}"
with urlopen(f"{release}/open-java-format-wasm-{version}.zip", timeout=90) as response:
    data = response.read()
if sha256(data).hexdigest() != digest:
    raise ValueError("Unexpected Open Java Format release checksum")
dest.mkdir(parents=True, exist_ok=True)
with ZipFile(BytesIO(data)) as archive:
    for name in ("open-java-format.js", "open-java-format.js.wasm"):
        (dest / name).write_bytes(archive.read(name))
with urlopen(f"https://raw.githubusercontent.com/openjavaformat/open-java-format/{version}/LICENSE", timeout=30) as response:
    (dest / "LICENSE.txt").write_bytes(response.read())
