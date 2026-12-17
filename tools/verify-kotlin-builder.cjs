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
    assert.equal((await versionButton.textContent()).trim(), '2.7.0');
    await versionButton.click();
    const releaseLink = page.locator('wa-popover[for="version-badge"] wa-button').filter({hasText:'Browse 2.7.0'});
    await releaseLink.waitFor({state:'visible'});
    assert.equal(await releaseLink.getAttribute('href'), 'https://repo.maven.apache.org/maven2/com/guicedee/bom/2.7.0/');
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
      assert(!build.includes('maven.guiced.net'));
      assert(build.includes(gradle ? 'mavenCentral()' : 'https://repo.maven.apache.org/maven2/'));
      if (gradle) {
        assert(build.includes('platform("com.guicedee:bom:2.7.0")'));
        assert(build.includes('implementation("com.guicedee:inject")'));
        assert(!build.includes('environmentVariable("GITHUB_TOKEN")'));
      } else {
        assert.match(build, /<groupId>com\.guicedee<\/groupId>\s*<artifactId>bom<\/artifactId>/);
        assert(build.includes('<guiced.version>2.7.0</guiced.version>'));
        assert.match(build, /<artifactId>bom<\/artifactId>\s*<version>\$\{guiced\.version\}<\/version>/);
        assert.match(build, /<groupId>com\.guicedee<\/groupId>\s*<artifactId>inject<\/artifactId>/);
      }
      if (nativeSdk) {
        assert(zip.file('my-service/NativeBuild.java'));
        assert(build.includes('firebase-admin') && build.includes('commercetools'));
        assert(build.includes(gradle ? 'com.guicedee.services:firebase-admin' : '<groupId>com.guicedee.services</groupId>'));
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
