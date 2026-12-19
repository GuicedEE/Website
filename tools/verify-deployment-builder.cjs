const http = require('node:http'), fs = require('node:fs'), path = require('node:path'), assert = require('node:assert/strict');
const {chromium} = require(process.env.PLAYWRIGHT_MODULE || 'playwright');
const JSZip = require('../target/webroot/guicedee-website/node_modules/jszip');
const root = path.resolve(__dirname, '../target/webroot/guicedee-website/dist/jwebmp/browser');
const server = http.createServer((req, res) => {
  let file = path.join(root, new URL(req.url, 'http://localhost').pathname);
  if (!fs.existsSync(file) || fs.statSync(file).isDirectory()) file = path.join(root, 'index.html');
  res.setHeader('Content-Type', ({'.html':'text/html','.js':'text/javascript','.css':'text/css','.json':'application/json','.svg':'image/svg+xml'})[path.extname(file)] || 'application/octet-stream');
  fs.createReadStream(file).pipe(res);
});
server.listen(0, '127.0.0.1', async () => {
  let browser;
  try {
    browser = await chromium.launch({headless:true});
    const page = await browser.newPage({acceptDownloads:true});
    const errors = [];
    page.on('pageerror', error => errors.push(error.message));
    await page.goto(`http://127.0.0.1:${server.address().port}/builder`);
    await page.waitForFunction(() => customElements.get('wa-select') && customElements.get('wa-switch'));

    page.setDefaultTimeout(15000);
    await page.setViewportSize({width:1440,height:900});
    const files = page.locator('#builder-files-dialog');
    await page.emulateMedia({reducedMotion:'reduce'});
    const preview = page.locator('.builder-preview');
    const select = preview.locator('wa-select[label="Target platform"]');
    const build = page.locator('wa-switch[name="useGradle"]');
    const output = path.resolve(__dirname, '../target/deploy-validation');
    fs.mkdirSync(output, {recursive:true});
    await page.locator('.builder-stack-toggle').click();
    await page.locator('#stack-shield-halved').click();
    const targets = {
      azure: ['infra/azure.bicep'],
      gcp: ['infra/cloud-run.yaml'],
      aws: ['infra/ecs.yaml'],
      firebase: ['infra/cloud-run.yaml', 'firebase.json', 'public/index.html'],
      kubernetes: ['infra/kubernetes.yaml'],
      none: []
    };
    for (const [id, extra] of Object.entries(targets)) {
      const gradle = ['gcp', 'firebase'].includes(id);
      if (await build.evaluate(el => el.checked) !== gradle) await build.click();
      if (id === 'firebase') await page.locator('wa-switch[name="useKotlin"]').click();
      if (id === 'kubernetes') {
        const runtime = page.locator('wa-select[label="Runtime target"]');
        await runtime.click();
        await runtime.locator('wa-option[value="native"]').click();
      }
      await select.click();
      await select.locator('wa-option[value="' + id + '"]').click();
      const download = page.waitForEvent('download');
      await preview.getByText('Download ZIP', {exact:true}).click();
      const bytes = fs.readFileSync(await (await download).path());
      fs.writeFileSync(path.join(output, id + '.zip'), bytes);
      const zip = await JSZip.loadAsync(bytes);
      const paths = Object.values(zip.files).filter(f => !f.dir).map(f => f.name.slice('my-service/'.length));
      await preview.getByText('Browse project files', {exact:true}).click();
      const rows = files.locator('.builder-file-row');
      await rows.first().waitFor();
      assert.equal(await files.evaluate(el =>
        getComputedStyle(el.shadowRoot.querySelector('dialog')).borderTopWidth), '3px');
      assert.deepEqual((await rows.allTextContents()).map(x => x.trim()).sort(), paths.map(x => path.basename(x)).sort());
      const expected = id === 'none' ? [] : ['Dockerfile', '.dockerignore', 'DEPLOYMENT.md',
        '.github/workflows/deploy.yml', ...extra, ...(gradle ? ['infra/runtime.gradle'] : [])];
      assert.deepEqual(paths.filter(x => /^(Dockerfile|\.dockerignore|DEPLOYMENT|\.github\/|infra\/|firebase.json|public\/)/.test(x)).sort(), expected.sort());
      if (id === 'kubernetes') {
        const metadata = zip.file(/reachability-metadata.json$/);
        assert.equal(metadata.length, 1);
        const {reflection} = JSON.parse(await metadata[0].async('string'));
        assert.ok(reflection.some(r => r.type === 'com.guicedee.rest.pathing.OperationRegistry' &&
          r.methods.some(m => m.name === 'setPackageFilter')));
      }
      for (const file of expected) {
        const code = await zip.file('my-service/' + file).async('string');
        assert.doesNotMatch(code, /@[A-Z_]+@|@@[a-z.-]+@@/);
        if (file === 'Dockerfile') {
          assert.match(code, /^ENV CLOUD=true HTTP_PORT=8080/m);
          assert.ok(code.includes(gradle ? 'FROM gradle:' : 'FROM maven:'));
          assert.equal(code.includes('native-image @target'), id === 'kubernetes');
          const runtime = code.slice(code.lastIndexOf('FROM '));
          const base = id === 'kubernetes' ? 'cc' : 'java25';
          assert.ok(runtime.startsWith('FROM gcr.io/distroless/' + base + '-debian13:nonroot\n'));
          assert.match(runtime, /USER 10001:10001\nENTRYPOINT \[.*\]\n$/);
          assert.ok(code.includes('\\\n    && '));
          assert.ok(code.split('\n').every(line => line.length <= 120));
        }
        if (file.endsWith('deploy.yml')) {
          assert.match(code, /workflow_dispatch:/);
          const guide = await zip.file('my-service/DEPLOYMENT.md').async('string');
          for (const [, variable] of code.matchAll(/vars\.([A-Z_]+)/g)) {
            assert.equal(guide.split('\n').filter(line => line === '- ' + variable).length, 1);
          }
          for (const [, template] of code.matchAll(/infra\/([a-z.-]+)/g)) {
            assert.ok(zip.file('my-service/infra/' + template));
          }
        }
        await rows.filter({hasText:path.basename(file)}).click();
        if (file.endsWith('.md')) {
          await files.getByText('Source', {exact:true}).click();
        }
        await page.waitForFunction(text => document.querySelector('#builder-files-dialog wa-code-highlighter')?.code === text, code);
        if (file.endsWith('.bicep')) {
          await page.waitForFunction(() => {
            const view = document.querySelector('#builder-files-dialog wa-code-highlighter');
            const source = view.shadowRoot?.querySelector('code');
            const keywords = [...(CSS.highlights.get('wa-keyword') || [])]
              .filter(range => source?.contains(range.startContainer)).map(range => range.toString());
            return view.language === 'bicep' && keywords.includes('param') && keywords.includes('resource');
          });
        }
        if (/\.ya?ml$/.test(file)) {
          const firstKey = code.split(':', 1)[0];
          await page.waitForFunction(key => {
            const view = document.querySelector('#builder-files-dialog wa-code-highlighter');
            const source = view.shadowRoot?.querySelector('code');
            return source && view.language === 'yaml' && [...CSS.highlights.values()].some(ranges =>
              [...ranges].some(range => source.contains(range.startContainer) && range.toString() === key));
          }, firstKey);
        }
        if (file === 'Dockerfile') {
          await page.waitForFunction(() => {
            const view = document.querySelector('#builder-files-dialog wa-code-highlighter');
            const code = view.shadowRoot?.querySelector('code');
            return code && view.language === 'dockerfile' && [...CSS.highlights.values()].some(ranges =>
              [...ranges].some(range => code.contains(range.startContainer) && range.toString() === 'FROM'));
          });
          const viewer = files.locator('wa-code-highlighter');
          assert.equal(await viewer.evaluate(el=>el.shadowRoot.querySelector('wa-copy-button').value),code);
        }
      }
      await page.keyboard.press('Escape');
      await rows.first().waitFor({state:'hidden'});
      console.log('PASS', id, expected.length);
    }
    assert.deepEqual(errors, []);
  } finally { await browser?.close(); server.close(); }
});

