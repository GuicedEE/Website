"""Regenerate the offline App Builder starter catalog from a committed IDE plugin tree."""
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile
import json
import re
import subprocess
import sys

site = Path(__file__).resolve().parents[1]
plugin = site.parent / 'intellij-plugin'
revision = sys.argv[1] if len(sys.argv) > 1 else 'ce1aee03633c1a04eca04930a98a22a6c2aafe13'
folder = 'src/main/resources/fileTemplates/j2ee/'
archive = ZipFile(BytesIO(subprocess.check_output(
    ['git', '-C', str(plugin), 'archive', '--format=zip', revision, folder, 'LICENSE'])))
# A template can belong to several choices. Alternatives live outside the build roots.
core = 'Module Configurator PreStartup PostStartup PreDestroy OnCallScopeEnter OnCallScopeExit Log4JConfigurator FileContentsPatternScanner FileContentsScanner PackageContentsScanner PathContentsScanner ScanModuleInclusions GuiceNewBindingAnnotation GuiceNewMethodInterceptor GuiceNewModule GuiceNewScopeAnnotation'
web = 'RouterConfiguration VertxConfigurator VertxStartup'
db = 'PersistenceModule'
auth = 'AuthenticationProvider AuthorizationProvider'
groups = {
    '*': core,
    'REST Services': 'RestService RestServiceImpl RestServiceNoService ' + web,
    'REST Client': 'RestClient',
    'Web Services (SOAP)': 'SoapServiceInterface SoapServiceImpl',
    'WebSockets': 'WebSocketChannel WebSocketMessageReceiver WebSocketOnPublish WebSocketPreConfiguration',
    'HTTP Proxy': 'HttpProxyModule', 'gRPC': 'GrpcModule',
    'Persistence (Hibernate Reactive)': db, 'JDBC (generic)': db,
    'MongoDB': 'MongoDBModule', 'Cassandra': 'CassandraModule', 'Redis': 'RedisModule',
    'Hazelcast': 'HazelcastServerConfig HazelcastClientConfig',
    'Vert.x clustering (Hazelcast)': 'HazelcastServerConfig',
    'RabbitMQ': 'RabbitMQConsumer RabbitMQPublisher RabbitMQConnection',
    'Kafka': 'KafkaConsumer', 'IBM MQ': 'IBMMQConsumer',
    'GraphQL': 'GraphQLSchemaProvider GraphQLDataLoaderProvider',
    'Health': 'HealthCheck ReadinessCheck StartupCheck', 'Mail Client': 'MailClient',
    'Service Registry': 'ServiceRegistryProvider ServiceStatusChangeListener',
    'Runtime Autoconfigure': 'RuntimeEnvironmentProvider',
    'OAuth2 / OIDC': 'AuthOAuth2', 'JWT': 'AuthJwt', 'ABAC': 'AuthAbac',
    'OTP / TOTP / HOTP': 'AuthOtp', 'Property File': 'AuthPropertyFile',
    'LDAP': 'AuthLdap', 'htpasswd': 'AuthHtpasswd', 'htdigest': 'AuthHtdigest',
    'REST + persistence': 'RestServiceWithSession RestServiceImplWithSession RestServiceImplWithSessionParam',
}
for key, names in groups.items():
    if names.startswith('Auth'):
        groups[key] += ' ' + auth
optional = set((core + ' ' + web + ' ' + auth + ' ' + groups['REST + persistence']
                + ' RestServiceNoService HazelcastClientConfig RabbitMQConnection').split()) - {'Module'}
values = dict(PACKAGE_NAME='__PACKAGE__', MODULE_NAME='__MODULE__', PATH='api/items',
    DATABASE_TYPE='__DATABASE__', PERSISTENCE_UNIT='default', CONNECTION_NAME='default',
    DATABASE_NAME='app', KEYSPACE='app', TOPIC_NAME='orders', QUEUE_NAME='orders',
    INTERFACE_NAME='AppSoapServiceInterface', REST_SERVICE_NAME='AppRestResource',
    EXCHANGE_NAME='orders', RABBIT_HOST='localhost',
    RABBIT_PORT='5672', RABBIT_USER='', RABBIT_PASSWORD='', RABBIT_VHOST='/',
    GRPC_HOST='localhost', GRPC_NAME='default', GRPC_PORT='9090',
    ORIGIN_HOST='localhost', ORIGIN_PORT='8081', PROXY_PORT='8080', PROXY_NAME='default',
    REDIS_NAME='default', REDIS_HOST='localhost', REDIS_PORT='6379', REDIS_DATABASE='0',
    MAX_POOL_SIZE='8', JWT_KEYSTORE_PATH='private.jceks', JWT_KEYSTORE_PASSWORD='',
    JWT_ISSUER='https://issuer.example.com', LDAP_URL='ldaps://ldap.example.com',
    LDAP_BASE_DN='dc=example,dc=com', OTP_ISSUER='__MODULE__', OAUTH2_CLIENT_ID='',
    OAUTH2_CLIENT_SECRET='', OAUTH2_DISCOVERY_URL='https://issuer.example.com/.well-known/openid-configuration',
    OAUTH2_SITE='https://issuer.example.com', HTPASSWD_FILE='.htpasswd', HTDIGEST_FILE='.htdigest',
    ABAC_POLICY_PATH='policies/admin.json', PROPERTY_FILE_PATH='auth.properties')
templates = {}
for path in sorted(archive.namelist()):
    if not path.endswith('.ft'):
        continue
    filename = Path(path).name
    key, lang, _ = filename.removeprefix('GuicedEE').split('.')
    text = archive.read(path).decode().replace('\r\n', '\n')
    text = text.replace('#if (${PACKAGE_NAME} && ${PACKAGE_NAME} != "")package ${PACKAGE_NAME};#end',
                        'package ${PACKAGE_NAME};').replace('#parse("File Header.java")', '')
    # The Java mail template predates MailService. Match the plugin's current Kotlin API.
    if key == 'MailClient' and lang == 'java':
        text = '''package ${PACKAGE_NAME};

import com.guicedee.mailclient.MailService;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import io.vertx.core.Future;
import io.vertx.ext.mail.MailResult;

public class ${NAME} {
    @Inject @Named("default")
    private MailService mail;

    public Future<MailResult> sendEmail(String to, String subject, String body) {
        return mail.sendText(to, subject, body);
    }
}'''
    # Normalize older wizard signatures to the same APIs as the current modules.
    if key == 'RestServiceWithSession':
        text = text.replace('${NAME}Service', '${NAME}ParamService')
    if key == 'WebSocketPreConfiguration' and lang == 'java':
        text = text.replace(' {', ' {\n    @Override public boolean enabled() { return true; }', 1)
    if key == 'ServiceStatusChangeListener' and lang == 'java':
        text = text.replace('import lombok.extern.log4j.Log4j2;', '').replace('@Log4j2', '')
        text = re.sub(r'log.info.*?;', 'System.out.println(serviceName + ": " + previousStatus + " -> " + newStatus);', text)
    if key == 'MongoDBModule':
        text = text.replace('.setDbName(', '.setDatabaseName(')
    if key == 'RabbitMQConnection':
        text = text.replace('@Verticle\n', '@Verticle("rabbit")\n')
    if key.startswith('Auth'):
        text = (text.replace('policyPath =', 'policyFiles =').replace('htdigestFile =', 'path =')
                .replace('htpasswdFile =', 'path =').replace('baseDn = "', 'authenticationQuery = "uid={0},')
                .replace('OAuth2Options.FlowType.', 'OAuth2Flow.').replace('callbackPath =', 'redirectUri =')
                .replace('otpType =', 'type =').replace('OtpAuthOptions.OtpType.', 'OtpType.')
                .replace('codeDigits =', 'passwordLength ='))
        text = re.sub(r'^    (discoveryUrl|issuer = "\$\{OTP_).*?\n', '', text, flags=re.M)
    args = dict(values, NAME='App' + key.replace('RestService', 'RestResource'))
    if key.startswith('RestServiceImplWithSession'):
        args['REST_SERVICE_NAME'] = 'AppRestResourceWithSession'
    if key.startswith('RestServiceImpl'):
        args['SERVICE_NAME'] = 'AppRestResource' + key[len('RestServiceImpl'):] + 'Service'
    package_info = '${NAME}' not in text and '${SERVICE_NAME}' not in text
    if package_info:
        args['PACKAGE_NAME'] += '.' + key.lower()
        optional.add(key)
    source = re.sub(r'\$\{([A-Z0-9_]+)\}', lambda m: args[m[1]], text).strip() + '\n'
    assert not re.search(r'#(if|end|parse)|\$\{[A-Z]',source), filename
    package = re.search(r'^package ([\w.]+)',source,re.M)[1]
    name = 'package-info' if package_info else args['SERVICE_NAME'] if key.startswith('RestServiceImpl') else args['NAME']
    templates.setdefault(key, {})[lang] = dict(file=filename, path=package.replace('.', '/') + '/' + name + '.' + lang, source=source)

assert set(templates) == set(' '.join(groups.values()).split()), set(templates) ^ set(' '.join(groups.values()).split())
catalog = dict(revision=revision, license=archive.read('LICENSE').decode(), templates=templates,
               optional=sorted(optional), groups={k:v.split() for k,v in groups.items()})
(site / 'src/main/resources/builder-templates.json').write_text(
    json.dumps(catalog, ensure_ascii=False, indent=2) + '\n', encoding='utf-8', newline='\n')
print(len(templates), 'families,', sum(map(len, templates.values())), 'templates at', revision)
