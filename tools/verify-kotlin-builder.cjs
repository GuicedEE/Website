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
    const versionButton = page.locator('wa-button#version-badge');
    assert.equal((await versionButton.textContent()).trim(), '2.7.0-SNAPSHOT');
    await versionButton.click();
    const snapshotLink = page.locator('wa-popover[for="version-badge"] wa-button').filter({hasText:'Browse 2.7.0-SNAPSHOT'});
    await snapshotLink.waitFor({state:'visible'});
    assert.equal(await snapshotLink.getAttribute('href'), 'https://maven.guiced.net/snapshots/guiced/net/bom/2.7.0-SNAPSHOT/');
    await page.keyboard.press('Escape');
    await page.locator('wa-select[label="Language"]').click();
    await page.getByRole('option', {name:'Kotlin',exact:true}).click();
    await page.waitForFunction(() => document.querySelector('wa-select[label="Language"]').value === 'kotlin');
    for (const nativeSdk of [false, true]) {
    if (nativeSdk) {
      await page.locator('wa-details[summary="Cloud SDKs"]').evaluate(el => { el.open = true; });
      await page.getByText('Firebase Admin', {exact:true}).click();
      await page.getByText('Commercetools SDK', {exact:true}).click();
      await page.locator('wa-select[label="Runtime target"]').click();
      await page.getByRole('option', {name:'Native image starter (SPI)'}).click();
      await page.locator('wa-button').filter({hasText:'Native image setup'}).click();
      const dialog = page.locator('#builder-native-dialog[open]');
      await dialog.locator('.builder-native-intro').getByText('GraalVM for JDK 25').waitFor({state:'visible'});
      await dialog.locator('.builder-native-guide').getByText('Build with Maven', {exact:true}).waitFor({state:'visible'});
      await dialog.getByText('Done', {exact:true}).click();
      await dialog.waitFor({state:'hidden'});
    }
    for (const gradle of [false, true]) {
      await page.locator('wa-switch[name="useGradle"]').evaluate((el, value) => {
        el.checked=value; el.dispatchEvent(new CustomEvent('wa-change', {bubbles:true}));
      }, gradle);
      const download = page.waitForEvent('download');
      await page.getByText('Download ZIP', {exact:true}).click();
      const zip = await JSZip.loadAsync(fs.readFileSync(await (await download).path()));
      assert(zip.file('my-service/src/main/kotlin/com/example/myservice/Boot.kt'), Object.keys(zip.files).join(', '));
      assert(zip.file('my-service/src/test/kotlin/com/example/myservice/test/BootTest.kt'));
      assert(!zip.file('my-service/src/main/java/com/example/myservice/Boot.java'));
      const build = await zip.file('my-service/' + (gradle ? 'build.gradle.kts' : 'pom.xml')).async('string');
      assert(build.includes('2.4.21'));
      assert(!build.includes('https://maven.pkg.github.com/guicedee/packages'));
      assert(build.includes('https://maven.guiced.net/releases/'));
      assert(build.includes('https://maven.guiced.net/snapshots/'));
      if (gradle) {
        assert(build.includes('platform("guiced.net:bom:2.7.0-SNAPSHOT")'));
        assert(build.includes('implementation("guiced.net:inject")'));
        assert(!build.includes('environmentVariable("GITHUB_TOKEN")'));
        assert(build.includes('releasesOnly()') && build.includes('snapshotsOnly()'));
      } else {
        assert.match(build, /<groupId>guiced\.net<\/groupId>\s*<artifactId>bom<\/artifactId>/);
        assert(build.includes('<guiced.version>2.7.0-SNAPSHOT</guiced.version>'));
        assert.match(build, /<artifactId>bom<\/artifactId>\s*<version>\$\{guiced\.version\}<\/version>/);
        assert.match(build, /<groupId>guiced\.net<\/groupId>\s*<artifactId>inject<\/artifactId>/);
        assert.match(build, /guiced\.net\/releases\/<\/url>\s*<snapshots><enabled>false<\/enabled><\/snapshots>/);
        assert.match(build, /guiced\.net\/snapshots\/<\/url>\s*<releases><enabled>false<\/enabled><\/releases>\s*<snapshots><enabled>true<\/enabled><\/snapshots>/);
      }
      if (nativeSdk) {
        assert(zip.file('my-service/NativeBuild.java'));
        assert(build.includes('firebase-admin') && build.includes('commercetools'));
        assert(build.includes(gradle ? 'guiced.net.services:firebase-admin' : '<groupId>guiced.net.services</groupId>'));
        assert((await zip.file('my-service/src/main/kotlin/com/example/myservice/Boot.kt').async('string')).includes('GUICEDEE_DISCOVERY_MODE'));
      }
      const out = path.resolve(__dirname, '../target/kotlin-generated', (gradle ? 'gradle' : 'maven') + (nativeSdk ? '-native-sdk' : ''));
      for (const [name,file] of Object.entries(zip.files)) {
        if (file.dir) continue;
        const dest = path.join(out,name);
        fs.mkdirSync(path.dirname(dest), {recursive:true});
        fs.writeFileSync(dest, await file.async('nodebuffer'));
      }
    }
    }
    assert.deepEqual(errors, []);
    console.log('PASS: Kotlin selection and downloaded Maven/Gradle sources, descriptors and tests');
  } catch(error) {console.error(error);process.exitCode=1;}
  finally {if(browser) await browser.close();server.close();}
});
