package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-native-image-deployment")
@NgRoutable(path = "platform/native-image-deployment")
public class NativeImageDeploymentPage extends WebsitePage<NativeImageDeploymentPage> implements INgComponent<NativeImageDeploymentPage> {
    public NativeImageDeploymentPage() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(headingText("h2", "l", "Choose a packaging target"));
        content.add(richText("Choose Native Image for a self-contained executable with fast startup or JLink for a tailored JVM.", "m"));
        content.add(infoNote("Include the application and its service providers at build time for either target."));
        content.add(headingText("h2", "l", "Build the health example"));
        content.add(richText("Start with the [Guiced Examples build guide](https://github.com/GuicedEE/Examples/blob/bbf8dbbc4382d8159b2f9090d4716bcf8f9f1a1a/tools/native-image/README.md). The verified Linux x86-64 environment used GraalVM CE JDK 25.0.5.1, Maven 4, Python 3 and a C toolchain. Run these commands from the Examples root.", "m"));
        content.add(codeBlockWithTitle("Build and launch on Linux", """
                native-image --version
                python3 tools/native-image/build.py Health/Basic
                ./Health/Basic/target/native-image/health-basic-example""", "bash"));
        content.add(headingText("h2", "l", "Package your application"));
        content.add(richText("In the [App Builder](/builder), select Native Image and download the project. Use its generated build instructions. Keep the module name, main class and artifact name aligned with your project.", "m"));
        content.add(codeBlockWithTitle("Maven starter with the default my-service coordinates", """
                mvn package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/native-libs
                java NativeBuild.java target/my-service-1.0.0-SNAPSHOT.jar target/native-libs my.service/com.example.myservice.Boot
                native-image -J-Xmx6g @target/native-image.args""", "bash"));
        var steps = grid(2);
        steps.add(usageCard("Prepare discovery", "Use SPI discovery and include providers, reflection metadata, resources and proxy definitions that the compiler cannot infer. Run NativeBuild inside the build environment so generated paths match.", "Build time",
                "Check the packaged application for reachability metadata before compiling. Exercise dynamically loaded providers in a native test as well.",
                fixedUsage("jar tf orders.jar | grep META-INF/native-image", "bash")));
        steps.add(usageCard("Test the executable", "Start it on a compatible host with its runtime libraries and configuration. Call the health endpoint, exercise each database or broker connection, then verify shutdown.", "Release check",
                "Start the executable with its deployment settings. Make a failed health check fail the smoke test.",
                fixedUsage("curl --fail --max-time 5 http://localhost:8080/health", "bash")));
        content.add(steps);
        content.add(richText("The 2.7 qualification ran 67 Guiced examples on Linux x86-64. Review the [verification report](https://github.com/GuicedEE/DevelopmentSuite/blob/master/docs/native-image/verification/cross-product.json) for fixture requirements and the tested binaries.", "m"));

        add(platformPage(PlatformTopic.NATIVE_IMAGE_DEPLOYMENT,
                "Build a GraalVM executable",
                "Compile a Guiced service for a specific operating system and CPU. The host can run it without installing a JDK.",
                content));
    }
}
