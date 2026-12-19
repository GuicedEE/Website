/** Offline checks for the integrations that need adapters or signed libraries. */
public class JlinkSmoke {
    private static Object construct(String type) throws Exception {
        return Class.forName(type).getConstructor().newInstance();
    }

    private static Object factory(String type, String method) throws Exception {
        return Class.forName(type).getMethod(method).invoke(null);
    }

    public static void main(String[] args) throws Exception {
        switch (args[0]) {
            case "all", "firebase-grpc" -> {
                factory("com.google.firebase.FirebaseOptions", "builder");
                Class<?> encoder = Class.forName("io.vertx.grpc.common.GrpcMessageEncoder");
                Class<?> format = Class.forName("io.vertx.grpc.common.WireFormat");
                Object message = factory("com.google.protobuf.Empty", "getDefaultInstance");
                if (!message.getClass().getModule().getName().equals("firebase.admin")) {
                    throw new AssertionError("Expected Firebase's Protobuf runtime");
                }
                for (String wire : new String[]{"PROTOBUF", "JSON"}) {
                    encoder.getMethod("encode", Object.class, format).invoke(
                            encoder.getMethod("encoder").invoke(null), message, format.getField(wire).get(null));
                }
                if (args[0].equals("firebase-grpc")) return;
                factory("javax.xml.stream.XMLInputFactory", "newFactory");
                Class.forName("com.github.luben.zstd.Zstd").getMethod("compress", byte[].class)
                        .invoke(null, new byte[]{1, 2, 3});
            }
            case "gRPC" -> factory("com.google.protobuf.util.JsonFormat", "printer");
            case "Oracle" -> java.sql.DriverManager.getDriver("jdbc:oracle:thin:@localhost:1521/XE");
            case "Cassandra" -> factory("com.datastax.oss.driver.api.core.CqlSession", "builder");
            case "IBM MQ" -> construct("com.ibm.mq.jakarta.jms.MQConnectionFactory");
            case "Azure Identity" -> {
                construct("com.azure.identity.ClientSecretCredentialBuilder");
                factory("com.azure.core.http.HttpClient", "createDefault");
            }
            case "TestContainers" -> {
                construct("org.junit.runner.JUnitCore");
                Class.forName("org.testcontainers.utility.DockerImageName")
                        .getMethod("parse", String.class).invoke(null, "redis:7");
            }
            case "Commercetools SDK" -> {
                construct("org.bouncycastle.jce.provider.BouncyCastleProvider");
                Class.forName("com.commercetools.api.models.product.Product");
            }
            case "OpenPDF" -> construct("org.openpdf.text.Document");
        }
    }
}
