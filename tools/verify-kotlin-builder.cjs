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
    const language = page.locator('wa-switch[name="useKotlin"]');
    const buildTool = page.locator('wa-switch[name="useGradle"]');
    const builderLanguage = page.locator('wa-select[label="Language"]');
    assert.equal(await language.evaluate(el => el.checked), false);
    assert.equal(await buildTool.evaluate(el => el.checked), true);
    await buildTool.click();
    await language.click();
    await page.waitForFunction(() => document.querySelector('wa-select[label="Language"]').value === 'kotlin');
    assert.equal(await buildTool.evaluate(el => el.checked), false);
    await page.goto(new URL('/getting-started#step-3', page.url()).href);
    const boot = page.locator('#step-3 wa-code-highlighter');
    await page.waitForFunction(() => document.querySelector('#step-3 wa-code-highlighter')?.code?.includes('object Boot'));
    const helloPom = await page.locator('#step-1 wa-code-highlighter').evaluate(el => el.code);
    assert.match(helloPom, /kotlin-maven-plugin/);
    assert.match(helloPom, /<artifactId>kotlin<\/artifactId>/);
    assert.doesNotMatch(helloPom, /<repositories\b/);
    assert.match(await page.locator('#step-2 wa-code-highlighter').evaluate(el => el.code), /requires com.guicedee.kotlin;/);
    const details = page.locator('#step-3 wa-details.code-details');
    assert.equal(await details.locator('[slot="summary"]').textContent(), 'Boot.kt');
    await page.evaluate(() => customElements.whenDefined('wa-details'));
    assert.equal(await details.evaluate(el => el.open), true);
    await boot.locator('pre').waitFor({state:'visible'});
    await language.click();
    await page.waitForFunction(() => document.querySelector('#step-3 wa-code-highlighter')?.code?.includes('public class Boot'));
    assert.equal(await details.evaluate(el => el.open), true);
    assert.equal(await details.locator('[slot="summary"]').textContent(), 'Boot.java');
    assert.equal(await boot.evaluate(el => el.language), 'java');
    await buildTool.click();
    await language.click();
    await page.waitForFunction(() => document.querySelector('#step-3 wa-code-highlighter')?.code?.includes('object Boot'));
    assert.match(await page.locator('#step-1 wa-code-highlighter').evaluate(el => el.code), /kotlin\("jvm"\)/);
    assert.match(await page.locator('#step-1 wa-code-highlighter').evaluate(el => el.code), /com\.guicedee:kotlin:/);
    await page.locator('wa-button[aria-label="Browse Project files for Hello World"]').click();
    const hello = page.locator('#hello-world-files-dialog');
    const checkFileIcons = async dialog => {
      const rows = dialog.locator('.builder-file-row');
      await rows.first().waitFor();
      assert.equal(await rows.locator('wa-icon[slot="start"][data-file-icon]').count(), await rows.count());
      assert.equal(await rows.filter({hasText:'Boot.kt'}).locator('wa-icon').getAttribute('data-file-icon'), 'code');
      assert.equal(await rows.filter({hasText:'build.gradle.kts'}).locator('wa-icon').getAttribute('data-file-icon'), 'gears');
    };
    await checkFileIcons(hello);
    assert.deepEqual(await hello.locator('.builder-folder-label').evaluateAll(es => es.map(e => e.title)),
      ['src/main/java', 'src/main/kotlin/com/example/hello']);
    await hello.locator('.builder-file-row').filter({hasText:'Boot.kt'}).click();
    await hello.locator('.builder-format-status').filter({hasText:'ms in WebAssembly'}).waitFor();
    await hello.getByText('Original', {exact:true}).click();
    await hello.locator('.builder-format-status').filter({hasText:'Original source'}).waitFor();
    await page.waitForFunction(() => Array.from(document.querySelectorAll('wa-dialog wa-code-highlighter')).some(el => el.code?.includes('object Boot')));
    await page.goto(new URL('/builder', page.url()).href);
    await builderLanguage.click();
    await page.getByRole('option', {name:'Java',exact:true}).click();
    await page.waitForFunction(() => document.querySelector('wa-switch[name="useKotlin"]').checked === false);
    const versionButton = page.locator('wa-button#version-badge');
    assert.equal((await versionButton.textContent()).trim(), '2.7.0');
    await versionButton.click();
    const notesLink = page.locator('wa-popover[for="version-badge"] wa-button[href="/releases#v2-7-0"]');
    await notesLink.waitFor({state:'visible'});
    const releaseLink = page.locator('wa-popover[for="version-badge"] wa-button').filter({hasText:'Browse Maven Central'});
    await releaseLink.waitFor({state:'visible'});
    assert.equal(await releaseLink.getAttribute('href'), 'https://repo.maven.apache.org/maven2/com/guicedee/bom/2.7.0/');
    await page.keyboard.press('Escape');
    await page.locator('wa-select[label="Language"]').click();
    await page.getByRole('option', {name:'Kotlin',exact:true}).click();
    await page.waitForFunction(() => document.querySelector('wa-select[label="Language"]').value === 'kotlin');
    await page.waitForFunction(() => document.querySelector('wa-switch[name="useKotlin"]').checked === true);
    assert.equal(await page.evaluate(() => localStorage.getItem('guicedee-language')), 'kotlin');
    const formatterRequests = [], kotlinRequests = [];
    page.on('request', request => {
      if (request.url().endsWith('/kotlin_fmt.wasm')) kotlinRequests.push(request.url());
      if (request.url().endsWith('/open-java-format.js.wasm')) formatterRequests.push(request.url());
    });
    const files = page.locator('#builder-files-dialog');
    // Wait for the opening animation before comparing dialog heights.
    await Promise.all([
      files.evaluate(el => new Promise(resolve => el.addEventListener('wa-after-show', () => resolve(true), {once:true}))),
      page.getByText('Browse project files', {exact:true}).first().click()
    ]);
    const viewer = files.locator('wa-code-highlighter');
    await viewer.locator('pre').waitFor({state:'visible'});
    await checkFileIcons(files);
    const folders = await files.locator('.builder-folder-label').evaluateAll(rows => rows.map(row => row.title));
    assert(folders.includes('src/main/java') && folders.includes('src/test/java'));
    assert(!folders.some(name => ['src', 'src/main', 'src/test'].includes(name)));
    const heights = [];
    for (const [name, language, sample] of [
      ['settings.gradle.kts', 'kotlin', 'rootProject.name'],
      ['build.gradle.kts', 'kotlin', 'plugins'],
      ['module-info.java', 'jpms', 'requires'],
      ['Boot.kt', 'kotlin', 'fun main']
    ]) {
      await files.locator('.builder-file-row').filter({hasText:name}).first().click();
      await viewer.locator('pre').filter({hasText:sample}).waitFor({state:'visible'});
      assert.equal(await viewer.evaluate(el => el.language), language);
      if (name === 'build.gradle.kts') assert.equal(formatterRequests.length, 0);
      if (name === 'module-info.java' || language === 'kotlin') {
        const status = files.locator('.builder-format-status');
        const timing = /^Formatted in (?:<1|\d+) ms in WebAssembly$/;
        await status.filter({hasText: timing}).waitFor();
        const formatted = await viewer.evaluate(el => el.code);
        await files.getByText('Original', {exact:true}).click();
        await status.filter({hasText:'Original source'}).waitFor();
        await files.getByText('Format', {exact:true}).click();
        await status.filter({hasText: timing}).waitFor();
        assert.equal(await viewer.evaluate(el => el.code), formatted);
        for (const wrap of [false, true]) {
          await files.getByText('Wrap lines', {exact:true}).click();
          await page.waitForFunction(value => document.querySelector('#builder-files-dialog wa-code-highlighter').wrap === value, wrap);
        }
        if (name === 'module-info.java') {
          assert.match(await viewer.evaluate(el => el.code), /\n    requires /);
          assert.equal(formatterRequests.length, 1);
        }
        assert.equal(kotlinRequests.length, 1);
      }
      heights.push(await files.evaluate(el => el.shadowRoot.querySelector('dialog').getBoundingClientRect().height));
    }
    assert.ok(Math.max(...heights) - Math.min(...heights) < 1, 'File selection resized the dialog: ' + heights.join(', '));
    await page.keyboard.press('Escape');
    await files.locator('.builder-file-browser').waitFor({state:'hidden'});
    for (const nativeSdk of [false, true]) {
    if (nativeSdk) {
      const groups = page.locator('.builder-module-groups');
      const order = await groups.locator(':scope > wa-details').evaluateAll(items => items.map(item => item.summary));
      const servicesIndex = order.indexOf('Services');
      assert.deepEqual(order.slice(servicesIndex - 4, servicesIndex), ['MicroProfile', 'Mail', 'Tests', 'Serial']);
      const discovery = groups.locator(':scope > wa-details[summary="Service Discovery"]');
      const services = groups.locator(':scope > wa-details[summary="Services"]');
      assert.equal(await discovery.locator('wa-checkbox').count(), 5);
      assert.deepEqual(await services.locator('wa-checkbox').allTextContents(), ['Firebase Admin', 'Commercetools SDK']);
      await services.evaluate(el => { el.open = true; });
      const selected = page.locator('.builder-preview .builder-selected-tags wa-tag');
      const preview = page.locator('.builder-preview');
      const platform = preview.locator('wa-select[label="Target platform"]');
      assert.equal(await preview.locator('wa-divider.builder-divider').count(), 1);
      for (const name of ['Azure Container Apps', 'GCP Cloud Run', 'AWS ECS on Fargate', 'Firebase Hosting', 'Kubernetes', 'None']) {
        await platform.click();
        await platform.locator('wa-option').filter({hasText:name}).click();
        const download = page.waitForEvent('download');
        await preview.getByText('Download ZIP', {exact:true}).click();
        const zip = await JSZip.loadAsync(fs.readFileSync(await (await download).path()));
        const guide = zip.file('my-service/DEPLOYMENT.md');
        if (name === 'None') assert.equal(guide, null);
        else assert.ok((await guide.async('string')).includes('Deploy my-service to ' + name));
        assert.equal(await selected.count(), 0);
      }
      const firebase = services.getByText('Firebase Admin', {exact:true});
      await firebase.click();
      await selected.first().waitFor();
      assert.equal(await preview.locator('wa-divider.builder-divider').count(), 2);
      const stacks = page.locator('.builder-stack');
      const more = page.locator('.builder-stack-more');
      assert.equal(await stacks.count(), 6);
      const toggle = page.locator('.builder-stack-toggle');
      assert.equal(await toggle.getAttribute('aria-expanded'), 'false');
      assert.equal(await stacks.first().isVisible(), false);
      assert.equal(await more.isVisible(), false);
      await toggle.click();
      await stacks.first().hover();
      await page.waitForFunction(() => document.querySelector('.builder-stack-tile wa-tooltip').open);
      await more.click();
      await stacks.nth(17).waitFor();
      await stacks.last().focus();
      await page.waitForFunction(() => document.querySelector('.builder-stack-tile:last-child wa-tooltip').open);
      assert.deepEqual(await stacks.locator('strong').allTextContents(),
        ['Cloud Microservices', 'Modulith', 'Enterprise Service Bus (ESB)', 'Event-Driven Worker',
         'JWT REST API', 'Live Dashboard', 'Serial Device Gateway', 'Reporting Service',
         'API Gateway', 'Commerce API', 'Notification Worker', 'Clustered Messaging',
         'gRPC Service', 'Audit Trail', 'Mobile Backend', 'Inventory Sync', 'Access Control API', 'Live Chat']);
      for (const tile of await page.locator('.builder-stack-tile').all()) {
        const description = tile.locator('button > span');
        assert.equal(await tile.locator('wa-tooltip').textContent(), await description.textContent());
        assert.equal(await description.evaluate(el => getComputedStyle(el).textOverflow), 'ellipsis');
      }
      const checkOpenGroups = async () => {
        const mismatches = await groups.locator(':scope > wa-details').evaluateAll(sections =>
          sections.filter(section => section.open !== Array.from(section.querySelectorAll('wa-checkbox'))
            .some(option => option.checked)).map(section => section.summary));
        assert.deepEqual(mismatches, []);
      };
      for (const preset of await stacks.all()) {
        const modules = (await preset.locator('span').textContent()).trim().split(' · ');
        await preset.click();
        await preset.locator('.builder-stack-check').waitFor({state:'visible'});
        const expectedModules = [...new Set(['Firebase Admin', ...modules])];
        assert.deepEqual(await selected.allTextContents(), expectedModules);
        const checked = await groups.locator('wa-checkbox').evaluateAll(items =>
          items.filter(el => el.checked).map(el => el.textContent.trim()));
        assert.deepEqual(checked.sort(), expectedModules.sort());
        await checkOpenGroups();

        // Reopen after every stack change and compare both files with this selection's ZIP.
        const download = page.waitForEvent('download');
        await page.locator('.builder-preview').getByText('Download ZIP', {exact:true}).click();
        const zip = await JSZip.loadAsync(fs.readFileSync(await (await download).path()));
        await page.getByText('Browse project files', {exact:true}).first().click();
        const build = await buildTool.evaluate(el => el.checked) ? 'build.gradle.kts' : 'pom.xml';
        const firstFile = files.locator('.builder-file-row').first();
        await firstFile.waitFor({state:'visible'});
        assert.equal((await firstFile.innerText()).trim(), build);
        assert.equal(await firstFile.getAttribute('aria-current'), 'true');
        const expected = await zip.file('my-service/' + build).async('string');
        if (build.endsWith('.kts')) {
          await files.locator('.builder-format-status').filter({hasText:'ms in WebAssembly'}).waitFor();
          await files.getByText('Original', {exact:true}).click();
        }
        await page.waitForFunction(text =>
          document.querySelector('#builder-files-dialog wa-code-highlighter').code === text, expected);
        await viewer.locator('pre').filter({hasText:'firebase-admin'}).waitFor({state:'visible'});
        assert.equal(await files.locator('.builder-file-path').count(), 0);
        await files.locator('.builder-file-row').filter({hasText:'MODULES.md'}).click();
        const markdown = files.locator('wa-markdown');
        await markdown.locator('h1, h2').first().waitFor();
        const raw = await zip.file('my-service/MODULES.md').async('string');
        assert.equal(await markdown.locator('script[type="text/markdown"]').textContent(), raw);
        await files.getByText('Source', {exact:true}).click();
        await viewer.waitFor();
        assert.equal(await viewer.evaluate(el => el.code), raw);
        await files.getByText('Preview', {exact:true}).click();
        await markdown.waitFor();
        await files.locator('.builder-file-row').filter({hasText:'module-info.java'}).first().click();
        const descriptor = 'my-service/src/main/java/module-info.java';
        await files.locator('.builder-file-row[aria-current="true"][title="' + descriptor + '"]').waitFor();
        assert.equal(await files.locator('.builder-file-summary').innerText(),
          (await preset.locator('strong').innerText()) + ' · ' + expectedModules.length + ' modules selected');
        await files.getByText('Original', {exact:true}).click();
        await files.locator('.builder-format-status').filter({hasText:'Original source'}).waitFor();
        assert.equal(await viewer.evaluate(el => el.code), await zip.file(descriptor).async('string'));
        await page.keyboard.press('Escape');
        await files.locator('.builder-file-browser').waitFor({state:'hidden'});
      }
      await toggle.click();
      await more.waitFor({state:'hidden'});
      assert.equal(await toggle.getAttribute('aria-expanded'), 'false');
      assert.equal(await stacks.first().isVisible(), false);
      await toggle.press('Enter');
      await stacks.last().locator('.builder-stack-check').waitFor({state:'visible'});
      assert.equal(await toggle.getAttribute('aria-expanded'), 'true');
      await more.click();
      await stacks.nth(6).waitFor({state:'detached'});
      assert.equal(await stacks.count(), 6);
      await more.click();
      await stacks.last().locator('.builder-stack-check').waitFor({state:'visible'});
      await stacks.last().click();
      await stacks.last().locator('.builder-stack-check').waitFor({state:'hidden'});
      assert.deepEqual(await selected.allTextContents(), ['Firebase Admin']);
      await checkOpenGroups();
      await selected.first().locator('[part="remove-button"]').click();
      await page.waitForFunction(() => !document.querySelector('.builder-selected-modules'));
      assert.equal(await firebase.evaluate(el => el.closest('wa-checkbox').checked), false);
      await firebase.click();
      await services.getByText('Commercetools SDK', {exact:true}).click();
      await selected.nth(1).waitFor({state:'attached'});
      assert.deepEqual(await selected.allTextContents(), ['Firebase Admin', 'Commercetools SDK']);
      for (const [group, item] of [['Documents & Reports', 'Apache POI OOXML (XLSX, DOCX, PPTX)'],
                                  ['Serial', 'jSerialComm'], ['Data & Files', 'Apache Commons CSV']]) {
        const section = groups.locator('wa-details[summary="' + group + '"]');
        await section.evaluate(el => { el.open = true; });
        await section.getByText(item, {exact:true}).click();
      }
      await page.locator('wa-select[label="Runtime target"]').click();
      await page.getByRole('option', {name:'Native image starter (SPI)'}).click();
      await page.locator('wa-button').filter({hasText:'Native image setup'}).click();
      const dialog = page.locator('#builder-native-dialog[open]');
      await dialog.locator('.builder-native-intro').getByText('GraalVM for JDK 25').waitFor({state:'visible'});
      await dialog.locator('.builder-native-guide').getByText('Build with Maven', {exact:true}).waitFor({state:'visible'});
      const commands = dialog.locator('.builder-native-guide wa-code-highlighter');
      await commands.first().locator('pre').waitFor({state:'visible'});
      assert.equal(await commands.count(), 2);
      assert.match(await commands.first().evaluate(el => el.code), /mvn package dependency:copy-dependencies/);
      assert.match(await commands.last().evaluate(el => el.code), /gradle jar copyNativeDependencies/);
      await dialog.getByText('Done', {exact:true}).click();
      await dialog.waitFor({state:'hidden'});
    }
    for (const gradle of [false, true]) {
      await page.locator('wa-switch[name="useGradle"]').evaluate((el, value) => {
        el.checked=value; el.dispatchEvent(new CustomEvent('wa-change', {bubbles:true}));
      }, gradle);
      const download = page.waitForEvent('download');
      await page.locator('.builder-preview').getByText('Download ZIP', {exact:true}).click();
      const zip = await JSZip.loadAsync(fs.readFileSync(await (await download).path()));
      assert(zip.file('my-service/src/main/kotlin/com/example/myservice/Boot.kt'), Object.keys(zip.files).join(', '));
      assert(zip.file('my-service/src/test/kotlin/com/example/myservice/test/BootTest.kt'));
      assert(!zip.file('my-service/src/main/java/com/example/myservice/Boot.java'));
      const build = await zip.file('my-service/' + (gradle ? 'build.gradle.kts' : 'pom.xml')).async('string');
      assert(build.includes('2.4.21'));
      assert.equal(build.split(gradle ? 'com.guicedee:kotlin:' : '<artifactId>kotlin</artifactId>').length, 2);
      const mainDescriptor = await zip.file('my-service/src/main/java/module-info.java').async('string');
      assert.equal(mainDescriptor.split('requires com.guicedee.kotlin;').length, 2);
      assert(!build.includes('https://maven.pkg.github.com/guicedee/packages'));
      assert(!build.includes('maven.guiced.net'));
      if (gradle) assert.match(build, /mavenCentral\(\)/);
      else assert.doesNotMatch(build, /<repositories\b/);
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
        assert(build.includes('apache-poi-ooxml') && build.includes('commons-csv'));
        if (gradle) assert(build.includes('com.fazecast:jSerialComm:2.11.4'));
        else assert.match(build, /<artifactId>jSerialComm<\/artifactId>\s*<version>2\.11\.4<\/version>/);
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
