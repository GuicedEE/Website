"""Exercise all generated Java samples with the real browser worker."""
import ast
import html
import re
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from threading import Thread
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / 'target/webroot/guicedee-website/src/app'
ASSETS = ROOT / 'src/main/resources/src/assets'


def samples():
    sources = {}
    for path in APP.rglob('*.html'):
        template = html.unescape(path.read_text(encoding='utf8'))
        for literal in re.findall(r"app\.formatJava\(('(?:\\.|[^'\\])*')\)", template):
            sources[ast.literal_eval(literal)] = path.stem
    assert 'RestOrdersPage' in sources.values(), 'Generate the Angular templates first'
    return sources


def content(code):
    # Open Java Format sorts imports.
    imports = re.findall(r'^import [^;]+;', code, re.M)
    body = re.sub(r'^import [^;]+;', '', code, flags=re.M)
    return sorted(imports), re.sub(r'\s+', '', body)


def main():
    sources = samples()
    fragments = ['return a+b;', 'service.call(1,2)', 'requires  example.api;',
                 '@Example(value=1)', 'value=@Nested(number=2)', 'client.send(1,2);']
    sources.update(dict.fromkeys(fragments, 'Fragment'))
    server = ThreadingHTTPServer(('127.0.0.1', 0), partial(SimpleHTTPRequestHandler, directory=ASSETS))
    Thread(target=server.serve_forever, daemon=True).start()
    with server, sync_playwright() as pw:
        browser = pw.chromium.launch()
        page = browser.new_page()
        page.goto(f'http://127.0.0.1:{server.server_port}/java-formatter/worker.js')
        results = page.evaluate("""async sources => {
            const worker = new Worker('/java-formatter/worker.js');
            return new Promise((resolve, reject) => {
                const results = [];
                let remaining = sources.length;
                const timer = setTimeout(() => reject(Error('Formatter timeout')), 60000);
                worker.onerror = e => reject(Error(e.message));
                worker.onmessage = ({data}) => {
                    results[data.id] = data.code;
                    if (--remaining === 0) {
                        clearTimeout(timer);
                        resolve(results);
                    }
                };
                sources.forEach((source, id) => worker.postMessage({source, id}));
            });
        }""", list(sources))
        browser.close()
        server.shutdown()
    failures = 0
    for (source, name), output in zip(sources.items(), results):
        if not output or content(source) != content(output) or (name == 'Fragment' and source == output.strip()):
            print(name, repr(source[:55]), repr((output or '')[:55]))
            failures += 1
    print(f'{len(sources)} samples, {failures} failures')
    assert not failures


if __name__ == '__main__':
    main()
