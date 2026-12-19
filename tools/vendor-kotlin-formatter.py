"""Refresh the self-hosted Scalar browser build and its license notices."""
import base64
import hashlib
import io
from pathlib import Path
import subprocess
import tarfile
from urllib.request import urlopen

version = '0.5.0'
digest = 'UT7kC6aHHE7djagZ3lPikW/9CM2oWCWwAbCPtjzMzGuACFWoN4AingnILgPzforOBVfesn3wypyXvk8LfG3syw=='
dest = Path(__file__).resolve().parents[1] / 'src/main/resources/src/assets/kotlin-formatter' / version
url = f'https://registry.npmjs.org/@scalar/kotlin-fmt/-/kotlin-fmt-{version}.tgz'
with urlopen(url, timeout=60) as response:
    data = response.read()
if hashlib.sha512(data).digest() != base64.b64decode(digest):
    raise ValueError('Unexpected Scalar Kotlin formatter checksum')

dest.mkdir(parents=True, exist_ok=True)
with tarfile.open(fileobj=io.BytesIO(data), mode='r:gz') as archive:
    for name in ('LICENSE', 'licenses/NOTICE.md', 'licenses/apache-2.0-LICENSE',
                 'dist/index.browser.js', 'dist/version.js', 'dist/format.js',
                 'dist/kotlin-formatter.js', 'dist/fetch-artifact.js',
                 'dist/to-artifact-bytes.js', 'dist/decompress-brotli.js'):
        path = dest / name
        path.parent.mkdir(exist_ok=True)
        path.write_bytes(archive.extractfile('package/' + name).read())
    # Serve plain WASM so static hosts need no special Brotli configuration or decoder.
    compressed = archive.extractfile('package/kotlin_fmt.wasm.br').read()
    expanded = subprocess.run(['node', '-e',
        "process.stdout.write(require('node:zlib').brotliDecompressSync(require('node:fs').readFileSync(0)))"],
        input=compressed, stdout=subprocess.PIPE, check=True)
    (dest / 'kotlin_fmt.wasm').write_bytes(expanded.stdout)
