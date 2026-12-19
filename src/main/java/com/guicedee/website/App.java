package com.guicedee.website;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.structures.NgField;
import com.jwebmp.core.base.angular.client.annotations.angular.NgDataType;
import com.jwebmp.core.base.angular.client.annotations.structures.NgSignal;
import com.jwebmp.core.base.angular.client.services.interfaces.INgDataType;

@NgDataType(NgDataType.DataTypeClass.Class)
@NgSignal(value = "false", type = "boolean", referenceName = "useKotlin")
@NgSignal(value = "true", type = "boolean", referenceName = "useGradle")
@NgSignal(value = "true", type = "boolean", referenceName = "darkMode")
@NgSignal(value = "'java'", type = "string", referenceName = "moduleLanguage")
@NgImportReference(value = "Injectable", reference = "@angular/core")
@NgImportReference(value = "inject", reference = "@angular/core", onParent = true, onSelf = false)
@NgField(value = "app: App = inject(App);", onParent = true, onSelf = false)
public class App implements INgDataType<App> {
    @Override
    public java.util.List<String> fields() {
        return java.util.List.of("""
                readonly snapshot = signal(localStorage.getItem('guicedee-channel') === 'snapshot');
                readonly snapshotRepo = 'https://maven.guiced.net/snapshots/';
                readonly mavenSnapshots = '<repositories>\\n    <repository>\\n        <id>guicednet-snapshots</id>\\n        <url>' +
                    this.snapshotRepo + '</url>\\n        <releases><enabled>false</enabled></releases>\\n' +
                    '        <snapshots><enabled>true</enabled></snapshots>\\n    </repository>\\n</repositories>';

                readonly releaseVersion = '2.7.0';
                readonly snapshotVersion = '2.8.0-SNAPSHOT';

                guicedVersion(): string {
                    return this.snapshot() ? this.snapshotVersion : this.releaseVersion;
                }

                selectChannel(snapshot: boolean) {
                    this.snapshot.set(snapshot);
                    localStorage.setItem('guicedee-channel', snapshot ? 'snapshot' : 'release');
                }

                versioned(source: string, snapshot = this.snapshot()): string {
                    if (!snapshot) return source;
                    return source.replaceAll(this.releaseVersion, this.snapshotVersion)
                        .replace(/^([ \\t]*)mavenCentral\\(\\)/m, '$&\\n$1maven("' + this.snapshotRepo + '")')
                        .replace(/^([ \\t]*)<dependencyManagement>/m, (_, indent) =>
                            this.mavenSnapshots.split('\\n').map(line => indent + line).join('\\n') + '\\n\\n' + indent + '<dependencyManagement>');
                }

                private javaWorker?: Worker;
                private readonly javaSamples = new Map<string, WritableSignal<string>>();
                private readonly pendingJava = new Map<number, WritableSignal<string>>();
                private javaRequest = 0;

                formatJava(source: string): string {
                    if (!source || typeof Worker === 'undefined') return source;
                    const cached = this.javaSamples.get(source);
                    if (cached) return cached();
                    const result = signal(source);
                    this.javaSamples.set(source, result);
                    const id = ++this.javaRequest;
                    try {
                        if (!this.javaWorker) {
                            const worker = new Worker('/java-formatter/worker.js');
                            this.javaWorker = worker;
                            worker.onmessage = ({data}) => {
                                if (data.code) this.pendingJava.get(data.id)?.set(data.code.trimEnd());
                                this.pendingJava.delete(data.id);
                            };
                            worker.onerror = () => {
                                worker.terminate();
                                this.javaWorker = undefined;
                                this.pendingJava.clear();
                            };
                        }
                        this.pendingJava.set(id, result);
                        this.javaWorker.postMessage({id, source});
                    } catch {
                        this.pendingJava.delete(id);
                    }
                    return result();
                }
                """);
    }

    @Override
    public String renderBeforeClass() {
        return "@Injectable({ providedIn: 'root' })\n";
    }
}
