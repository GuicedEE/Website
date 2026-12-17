# com.guicedee.services:hibernate-core

Modular Hibernate ORM with native-image metadata.

- Version line: `2.7.0`.
- Packaging: `jar`.
- JPMS module: `org.hibernate.orm.core`.
- [Source POM](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/pom.xml).
- [Reference guide](https://guicedee.com/reference/overview.md).

## Direct dependency declarations

Versions may be supplied by the BOM or properties in the linked POM; this is not a flattened dependency lock.

- `org.hibernate.accessor:hibernate-accessor-bytebuddy`; scope `compile`.
- `org.hibernate.models:hibernate-models`; scope `compile`; optional.
- `com.guicedee:client`; scope `compile`.
- `jakarta.persistence:jakarta.persistence-api`; scope `compile`.
- `jakarta.xml.bind:jakarta.xml.bind-api`; scope `compile`.
- `jakarta.transaction:jakarta.transaction-api`; scope `compile`.
- `com.guicedee.services:jandex`; scope `compile`.
- `com.fasterxml:classmate`; scope `compile`.
- `jakarta.enterprise:jakarta.enterprise.cdi-api`; scope `compile`.
- `tools.jackson.core:jackson-databind`; scope `compile`.
- `org.postgresql:postgresql`; scope `provided`; optional.
- `com.oracle.database.jdbc:ojdbc11`; scope `provided`; optional.
- `org.antlr:antlr4-runtime`; scope `compile`; optional.
- `org.hibernate.orm:hibernate-core`; scope `compile`; optional.
- `net.bytebuddy:byte-buddy`; scope `compile`.
- `org.jboss.logging:jboss-logging`; scope `compile`.
- `jakarta.validation:jakarta.validation-api`; scope `compile`.
- `org.mockito:mockito-core`; scope `test`.
- `org.junit.jupiter:junit-jupiter-api`; scope `test`.

## JPMS descriptor

```java
module org.hibernate.orm.core {
    requires com.guicedee.client;
    requires transitive java.sql;
    // requires com.guicedee.guicedinjection;

    requires java.naming;
    requires transitive jakarta.xml.bind;
    requires transitive jakarta.transaction;
    requires transitive jakarta.persistence;
    requires transitive jakarta.validation;
    // requires transitive org.hibernate.commons.annotations;
    requires transitive tools.jackson.databind;
    requires static com.fasterxml.jackson.databind;
    requires static com.fasterxml.jackson.core;
    requires org.jboss.logging;
    requires jandex;
    requires com.fasterxml.classmate;
    //  requires org.apache.commons.compress;
    //  requires javassist;
    requires static antlr;
    requires java.desktop;
    requires org.hibernate.accessor;
    requires org.hibernate.accessor.bytebuddy;
    requires net.bytebuddy;

    //  requires java.management;
    //  requires dom4j;

    // requires java.compiler;

    //  requires static jakarta.enterprise.cdi;
    // requires transitive jakarta.validation;
    requires transitive jakarta.inject;

    //  requires jdk.unsupported;

    //  requires java.instrument;

    //  requires static ant;
    //  requires jakarta.security.jacc.api;

    uses org.hibernate.boot.registry.selector.StrategyRegistrationProvider;
    uses org.hibernate.boot.registry.selector.spi.StrategyCreator;
    uses org.hibernate.boot.registry.selector.spi.StrategySelector;
    uses org.hibernate.engine.transaction.jta.platform.spi.JtaPlatformProvider;

    // 6.2
    // uses org.hibernate.boot.spi.MetadataBuilderContributor;
    // uses org.hibernate.boot.spi.AdditionalMappingContributor;
    // uses org.hibernate.query.criteria.spi.CriteriaBuilderExtension;

    exports org.hibernate.query.criteria;

    // 6.4
    uses org.hibernate.bytecode.spi.BytecodeProvider;
    uses org.hibernate.boot.model.TypeContributor;

    opens org.hibernate.internal to
            org.jboss.logging;
    opens org.hibernate.internal.log to
            org.jboss.logging;
    opens org.hibernate.resource.beans.internal to
            org.jboss.logging;
    opens org.hibernate.internal.util.xml to
            org.jboss.logging;
    opens org.hibernate.engine.jdbc.spi to
            org.jboss.logging;
    opens org.hibernate.cache.spi to
            org.jboss.logging;
    // opens org.hibernate.bytecode to org.jboss.logging;

    // exports com.guicedee.modules.services.hibernate to com.guicedee.guicedpersistence;

    exports org.hibernate.metamodel to
            org.jboss.logging,
            org.hibernate.reactive;
    exports org.hibernate.metamodel.internal to
            org.jboss.logging,
            org.hibernate.reactive;
    exports org.hibernate.metamodel.mapping to
            org.jboss.logging,
            org.hibernate.reactive;

    exports org.hibernate.sql.exec to
            org.jboss.logging,
            org.hibernate.reactive;

    opens org.hibernate.sql.exec to
            org.jboss.logging;

    exports org.hibernate.sql.results to
            org.jboss.logging,
            org.hibernate.reactive;

    opens org.hibernate.sql.results to
            org.jboss.logging;

    exports org.hibernate.bytecode.enhance.internal.tracker;
    exports org.hibernate.engine.jdbc.env.internal to
            org.jboss.logging,
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.batch to
            org.jboss.logging;
    exports org.hibernate.service.spi;
    exports org.hibernate.engine.jdbc.connections.internal;
    exports org.hibernate.internal.log;
    exports org.hibernate.internal.util.config;
    exports org.hibernate;
    // exports org.hibernate.action.internal;
    exports org.hibernate.action.spi;
    exports org.hibernate.query;
    // exports org.hibernate.internal;
    // exports org.hibernate.internal.build;
    // exports org.hibernate.internal.log;
    // exports org.hibernate.internal.util;
    // exports org.hibernate.internal.util.beans;
    // exports org.hibernate.internal.util.collections;
    // exports org.hibernate.internal.util.compare;
    // exports org.hibernate.internal.util.config;
    // exports org.hibernate.internal.util.io;
    // exports org.hibernate.internal.util.jndi;
    // exports org.hibernate.internal.util.type;
    // exports org.hibernate.internal.util.xml;
    exports org.hibernate.annotations;
    exports org.hibernate.boot;
    exports org.hibernate.resource.transaction.spi;

    // opens org.hibernate.jpa.boot.internal to tools.jackson.databind;

    exports org.hibernate.bytecode.enhance.internal.bytebuddy;
    exports org.hibernate.jpa.boot.internal;
    // exports org.hibernate.jpa.boot.spi;
    // exports org.hibernate.boot.internal;
    // exports org.hibernate.boot.archive.internal;
    exports org.hibernate.boot.scan.spi;
    // exports org.hibernate.boot.archive.scan.internal;
    exports org.hibernate.boot.archive.spi;
    // exports org.hibernate.boot.cfgxml.internal;
    exports org.hibernate.boot.cfgxml.spi;
    exports org.hibernate.boot.jaxb;
    // exports org.hibernate.boot.jaxb.internal;
    // exports org.hibernate.boot.jaxb.hbm.internal;
    exports org.hibernate.boot.jaxb.hbm.spi;
    exports org.hibernate.boot.jaxb.spi;
    exports org.hibernate.boot.model;
    // exports org.hibernate.boot.model.convert.internal;
    exports org.hibernate.boot.model.convert.spi;
    exports org.hibernate.boot.model.naming;
    // exports org.hibernate.boot.model.process.internal;
    exports org.hibernate.boot.model.process.spi;
    exports org.hibernate.boot.model.relational;
    // exports org.hibernate.boot.model.source.internal;
    // exports org.hibernate.boot.model.source.internal.annotations;
    exports org.hibernate.boot.model.source.internal.hbm;
    exports org.hibernate.boot.model.source.spi;
    exports org.hibernate.boot.registry;
    // exports org.hibernate.boot.registry.internal;
    // exports org.hibernate.boot.registry.classloading.internal;
    exports org.hibernate.boot.registry.classloading.spi;
    exports org.hibernate.boot.registry.selector;
    // exports org.hibernate.boot.registry.selector.internal;
    exports org.hibernate.boot.registry.selector.spi;
    exports org.hibernate.boot.spi;
    exports org.hibernate.boot.xsd;
    // exports org.hibernate.bytecode;
    exports org.hibernate.bytecode.spi;
    exports org.hibernate.bytecode.internal.none;
    /*  exports org.hibernate.bytecode.internal.bytebuddy;
    exports org.hibernate.bytecode.internal.javassist;*/
    // exports org.hibernate.bytecode.enhance;
    exports org.hibernate.bytecode.enhance.spi;
    exports org.hibernate.bytecode.enhance.spi.interceptor;
    // exports org.hibernate.bytecode.enhance.internal;
    /*
        exports org.hibernate.bytecode.enhance.internal.bytebuddy;
        exports org.hibernate.bytecode.enhance.internal.javassist;
        exports org.hibernate.bytecode.enhance.internal.tracker;
    */

    exports org.hibernate.cache;
    exports org.hibernate.cache.spi;
    exports org.hibernate.cache.spi.access;
    exports org.hibernate.cache.spi.entry;
    exports org.hibernate.cache.spi.support;
    // exports org.hibernate.cache.internal;
    // exports org.hibernate.cache.cfg;
    exports org.hibernate.cache.cfg.spi;
    // exports org.hibernate.cache.cfg.internal;

    exports org.hibernate.cfg;
    // exports org.hibernate.cfg.annotations;
    // exports org.hibernate.cfg.annotations.reflection;
    // exports org.hibernate.cfg.beanvalidation;
    // exports org.hibernate.classic;

    exports org.hibernate.collection.spi;
    // exports org.hibernate.collection.internal;
    exports org.hibernate.context;
    exports org.hibernate.context.spi;
    // exports org.hibernate.context.internal;

    // exports org.hibernate.criterion;
    exports org.hibernate.dialect;
    exports org.hibernate.dialect.function;


    exports org.hibernate.dialect.lock;



    //  exports org.hibernate.ejb;
    exports org.hibernate.engine;
    exports org.hibernate.engine.spi;
    // exports org.hibernate.engine.internal;
    exports org.hibernate.engine.config.spi;
    // exports org.hibernate.engine.config.internal;
    exports org.hibernate.engine.jdbc;
    exports org.hibernate.engine.jdbc.spi;
    // exports org.hibernate.engine.jdbc.internal;
    exports org.hibernate.engine.jdbc.batch.spi;
    //  exports org.hibernate.engine.jdbc.batch.internal;
    exports org.hibernate.engine.jdbc.connections.spi;
    // exports org.hibernate.engine.jdbc.connections.internal;
    exports org.hibernate.engine.jdbc.cursor.spi;
    //  exports org.hibernate.engine.jdbc.cursor.internal;
    exports org.hibernate.engine.jdbc.dialect.spi;
    //  exports org.hibernate.engine.jdbc.dialect.internal;
    exports org.hibernate.engine.jdbc.env.spi;
    //  exports org.hibernate.engine.jdbc.env.internal;
    exports org.hibernate.engine.jndi.spi;
    //  exports org.hibernate.engine.jndi.internal;
    //  exports org.hibernate.engine.loading.internal;
    exports org.hibernate.engine.profile;
    exports org.hibernate.engine.query.spi;
    //  exports org.hibernate.engine.query.internal;

    //  exports org.hibernate.engine.transaction.internal.jta;
    exports org.hibernate.engine.transaction.jta.platform.spi;
    exports org.hibernate.engine.transaction.jta.platform.internal;
    exports org.hibernate.event.spi;
    //  exports org.hibernate.event.internal;
    exports org.hibernate.event.service.spi;
    //  exports org.hibernate.event.service.internal;
    exports org.hibernate.exception;
    exports org.hibernate.exception.spi;
    //  exports org.hibernate.exception.internal;
    exports org.hibernate.graph.spi;
    // exports org.hibernate.hql.spi;
    //  exports org.hibernate.hql.internal;

    // exports org.hibernate.hql.internal.classic;
    // exports org.hibernate.hql.internal.ast.exec;
    // exports org.hibernate.hql.internal.ast.tree;
    // exports org.hibernate.hql.internal.ast.util;
    exports org.hibernate.id;
    exports org.hibernate.id.enhanced;
    // exports org.hibernate.id.factory;
    // exports org.hibernate.id.factory.spi;
    // exports org.hibernate.id.factory.internal;
    exports org.hibernate.id.insert;
    exports org.hibernate.id.uuid;
    exports org.hibernate.integrator.spi;
    // exports org.hibernate.integrator.internal;
    exports org.hibernate.jdbc;
    //  exports org.hibernate.jmx.spi;
    // exports org.hibernate.jmx.internal;
    exports org.hibernate.jpa;
    // exports org.hibernate.jpa.graph.internal;
    exports org.hibernate.jpa.event.spi;
    // exports org.hibernate.jpa.event.internal;
    exports org.hibernate.jpa.spi;
    // exports org.hibernate.jpa.internal;
    // exports org.hibernate.jpa.internal.enhance;
    // exports org.hibernate.jpa.internal.util;
    exports org.hibernate.jpa.boot.spi;
    //  exports org.hibernate.jpa.boot.internal;

    // exports org.hibernate.loader;
    // exports org.hibernate.loader.hql;
    // exports org.hibernate.loader.spi;
    // exports org.hibernate.loader.internal;
    //  exports org.hibernate.loader.collection;
    // exports org.hibernate.loader.collection.plan;
    // exports org.hibernate.loader.criteria;
    // exports org.hibernate.loader.custom;
    // exports org.hibernate.loader.custom.sql;
    // exports org.hibernate.loader.entity;
    // exports org.hibernate.loader.entity.plan;
    //  exports org.hibernate.loader.plan.spi;
    // exports org.hibernate.loader.plan.build.spi;
    // exports org.hibernate.loader.plan.build.internal;
    // exports org.hibernate.loader.plan.build.internal.returns;
    // exports org.hibernate.loader.plan.build.internal.spaces;
    // exports org.hibernate.loader.plan.exec.query.spi;
    // exports org.hibernate.loader.plan.exec.query.internal;
    // exports org.hibernate.loader.plan.exec.spi;
    // exports org.hibernate.loader.plan.exec.internal;
    // exports org.hibernate.loader.plan.exec.process.spi;
    // exports org.hibernate.loader.plan.exec.process.internal;

    //  exports org.hibernate.lob;
    opens org.hibernate.mapping;
    // exports org.hibernate.metadata;
    //  exports org.hibernate.metamodel.spi;
    // exports org.hibernate.metamodel.internal;
    // exports org.hibernate.metamodel.model.convert.spi;
    // exports org.hibernate.metamodel.model.convert.internal;
    exports org.hibernate.metamodel.model.domain;
    // exports org.hibernate.param;
    exports org.hibernate.persister.spi;
    // exports org.hibernate.persister.internal;
    exports org.hibernate.persister.collection;
    exports org.hibernate.persister.entity;
    //  exports org.hibernate.persister.walking.spi;
    // exports org.hibernate.persister.walking.internal;

    exports org.hibernate.proxy;
    exports org.hibernate.pretty;
    exports org.hibernate.procedure;
    //  exports org.hibernate.procedure.spi;
    // exports org.hibernate.procedure.internal;
    exports org.hibernate.property.access.spi;
    // exports org.hibernate.property.access.internal;
    /*
    exports org.hibernate.proxy.map;
    exports org.hibernate.proxy.pojo;
    exports org.hibernate.proxy.pojo.bytebuddy;
    exports org.hibernate.proxy.pojo.javassist;
    exports org.hibernate.resource.transaction;*/
    //  exports org.hibernate.resource.transaction.spi;
    // exports org.hibernate.resource.transaction.internal;
    // exports org.hibernate.resource.transaction.backend.jdbc.spi;
    // exports org.hibernate.resource.transaction.backend.jdbc.internal;
    // exports org.hibernate.resource.transaction.backend.jta.internal.synchronization;
    //  exports org.hibernate.resource.transaction.backend.jta.internal;
    // exports org.hibernate.resource.jdbc.internal;
    //  exports org.hibernate.resource.jdbc.spi;
    exports org.hibernate.resource.jdbc;

    // exports org.hibernate.result.internal;
    // exports org.hibernate.result.spi;
    // exports org.hibernate.secure.internal;
    // exports org.hibernate.secure.spi;
    exports org.hibernate.sql;
    // exports org.hibernate.sql.ordering.antlr;
    exports org.hibernate.stat;
    //  exports org.hibernate.stat.internal;
    /*  exports org.hibernate.stat.spi;
    exports org.hibernate.tool.enhance;
    exports org.hibernate.tool.hbm2ddl;
    exports org.hibernate.tool.instrument.javassist;*/
    // exports org.hibernate.tool.schema.internal.exec;
    // exports org.hibernate.tool.schema.internal;
    /*  exports org.hibernate.tool.schema;
    exports org.hibernate.tool.schema.spi;
    exports org.hibernate.tool.schema.extract.internal;
    exports org.hibernate.tool.schema.extract.spi;*/

    /*  exports org.hibernate.tuple;
    exports org.hibernate.tuple.component;
    exports org.hibernate.tuple.entity;*/
    exports org.hibernate.type;
    //  exports org.hibernate.type.internal;
    //  exports org.hibernate.type.spi;
    exports org.hibernate.type.descriptor;
    // exports org.hibernate.type.descriptor.spi;
    exports org.hibernate.type.descriptor.converter;
    exports org.hibernate.type.descriptor.java;
    //  exports org.hibernate.type.descriptor.java.spi;
    exports org.hibernate.type.descriptor.sql;
    // exports org.hibernate.type.descriptor.sql.spi;
    exports org.hibernate.usertype;
    exports org.hibernate.boot.archive.internal;

    opens org.hibernate;
    opens org.hibernate.jpa;


    opens org.hibernate.xsd.cfg;
    opens org.hibernate.xsd.mapping;
    opens org.hibernate.boot.jaxb.configuration.spi;
    opens org.hibernate.boot.jaxb.mapping.spi to
            jakarta.xml.bind;
    opens org.hibernate.boot.jaxb.hbm.spi to
            jakarta.xml.bind;

    // opens org.hibernate.jpa.boot.internal to tools.jackson.databind;

    //  exports org.hibernate.internal.util.config to com.hazelcast.all, com.hazelcast.hibernate;

    // exports org.hibernate.cache.internal;
    // exports org.hibernate.internal.util;

    // provides com.guicedee.client.services.config.IFileContentsScanner with
    // org.hibernate.boot.archive.internal.PersistenceFileHandler;
    // provides com.guicedee.client.services.lifecycle.IGuiceConfigurator with
    // org.hibernate.boot.archive.internal.GuicedConfigurator;
    // provides com.guicedee.client.services.config.IPathContentsRejectListScanner with
    // com.guicedee.modules.services.hibernate.GuiceInjectionMetaInfScannerExclusions;
    // provides com.guicedee.client.services.config.IPathContentsScanner with
    // com.guicedee.modules.services.hibernate.GuiceInjectionMetaInfScanner;

    // 6.0.1.Final
    uses org.hibernate.event.spi.EventEngineContributor;
    uses org.hibernate.integrator.spi.Integrator;
    uses org.hibernate.boot.registry.selector.spi.DialectSelector;
    uses org.hibernate.service.spi.ServiceContributor;
    // uses org.hibernate.id.factory.spi.GenerationTypeStrategyRegistration;
    uses org.hibernate.boot.spi.MetadataSourcesContributor;
    uses org.hibernate.boot.spi.MetadataBuilderInitializer;
    uses org.hibernate.boot.spi.MetadataBuilderFactory;
    uses org.hibernate.engine.jdbc.dialect.spi.DialectResolver;


    uses org.hibernate.boot.spi.SessionFactoryBuilderFactory;
    uses org.hibernate.service.spi.SessionFactoryServiceContributor;
    uses org.hibernate.boot.model.FunctionContributor;
    uses org.hibernate.boot.spi.MetadataBuilderContributor;
    uses org.hibernate.boot.spi.AdditionalMappingContributor;


    uses org.hibernate.query.criteria.spi.CriteriaBuilderExtension;

    exports org.hibernate.action.queue.internal.support to org.hibernate.reactive;
    exports org.hibernate.action.queue.spi to org.hibernate.reactive;
    exports org.hibernate.action.queue.spi.decompose to org.hibernate.reactive;
    exports org.hibernate.action.queue.spi.decompose.collection to org.hibernate.reactive;
    exports org.hibernate.action.queue.spi.plan to org.hibernate.reactive;
    exports org.hibernate.boot.registry.internal to org.hibernate.reactive;
    exports org.hibernate.cascade.spi to org.hibernate.reactive;
    exports org.hibernate.context.internal to org.hibernate.reactive;
    exports org.hibernate.dialect.constraint.spi to org.hibernate.reactive;
    exports org.hibernate.dialect.generated.spi to org.hibernate.reactive;
    exports org.hibernate.dialect.identity.spi to org.hibernate.reactive;
    exports org.hibernate.dialect.jdbc.spi to org.hibernate.reactive;
    exports org.hibernate.dialect.lock.internal to org.hibernate.reactive;
    exports org.hibernate.dialect.mutation.spi to org.hibernate.reactive;
    exports org.hibernate.dialect.sequence.spi to org.hibernate.reactive;
    exports org.hibernate.dialect.sql.ast.spi to org.hibernate.reactive;
    exports org.hibernate.dialect.temptable.internal to org.hibernate.reactive;
    exports org.hibernate.dialect.temptable.spi to org.hibernate.reactive;
    exports org.hibernate.dialect.type.internal to org.hibernate.reactive;
    exports org.hibernate.engine.creation.internal.options to org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.env to org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.proxy to org.hibernate.reactive;
    exports org.hibernate.event.jpa.spi to org.hibernate.reactive;
    exports org.hibernate.graph.internal to org.hibernate.reactive;
    exports org.hibernate.internal.find to org.hibernate.reactive;
    exports org.hibernate.mapping to org.hibernate.reactive;
    exports org.hibernate.models.spi to org.hibernate.reactive;
    exports org.hibernate.procedure.spi to org.hibernate.reactive;
    exports org.hibernate.query.named.internal to org.hibernate.reactive;
    exports org.hibernate.query.named.spi to org.hibernate.reactive;
    exports org.hibernate.query.results.internal.dynamic to org.hibernate.reactive;
    exports org.hibernate.query.results.spi to org.hibernate.reactive;
    exports org.hibernate.query.specification to org.hibernate.reactive;
    exports org.hibernate.query.specification.internal to org.hibernate.reactive;
    exports org.hibernate.query.sqm.function to org.hibernate.reactive;
    exports org.hibernate.query.sqm.mutation.internal to org.hibernate.reactive;
    exports org.hibernate.query.sqm.mutation.internal.cte to org.hibernate.reactive;
    exports org.hibernate.query.sqm.mutation.internal.temptable to org.hibernate.reactive;
    exports org.hibernate.query.sqm.sql.spi to org.hibernate.reactive;
    exports org.hibernate.query.sqm.tree.spi to org.hibernate.reactive;
    exports org.hibernate.query.sqm.tree.spi.delete to org.hibernate.reactive;
    exports org.hibernate.query.sqm.tree.spi.domain to org.hibernate.reactive;
    exports org.hibernate.query.sqm.tree.spi.from to org.hibernate.reactive;
    exports org.hibernate.query.sqm.tree.spi.insert to org.hibernate.reactive;
    exports org.hibernate.query.sqm.tree.spi.select to org.hibernate.reactive;
    exports org.hibernate.query.sqm.tree.spi.update to org.hibernate.reactive;
    exports org.hibernate.resource.beans.internal to org.hibernate.reactive;
    exports org.hibernate.sql.ast.internal.model.builder to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.creation to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.model to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.model.builder to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.query to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.query.cte to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.query.expression to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.query.from to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.query.predicate to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.query.select to org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi.translation to org.hibernate.reactive;
    exports org.hibernate.sql.exec.internal.lock to org.hibernate.reactive;
    exports org.hibernate.sql.results.caching.internal to org.hibernate.reactive;
    exports org.hibernate.sql.results.graph.basic to org.hibernate.reactive;
    exports org.hibernate.sql.results.graph.collection to org.hibernate.reactive;
    exports org.hibernate.sql.results.graph.embeddable to org.hibernate.reactive;
    exports org.hibernate.sql.spi to org.hibernate.reactive;
    exports org.hibernate.sql.spi.mutation to org.hibernate.reactive;
    exports org.hibernate.sql.spi.mutation.jdbc to org.hibernate.reactive;
    exports org.hibernate.type.descriptor.converter.spi to org.hibernate.reactive;
    exports org.hibernate.type.descriptor.sql.internal to org.hibernate.reactive;
    exports org.hibernate.type.format to org.hibernate.reactive;
    exports org.hibernate.type.internal to org.hibernate.reactive;

    provides jakarta.persistence.spi.PersistenceProvider with
            org.hibernate.jpa.HibernatePersistenceProvider;
    provides org.hibernate.bytecode.spi.BytecodeProvider with
            org.hibernate.bytecode.internal.bytebuddy.BytecodeProviderImpl;
    provides org.hibernate.boot.scan.spi.ScanningProvider with
            com.guicedee.modules.services.hibernate.scan.ClassGraphScannerFactory;

    opens org.hibernate.cache.internal to org.graalvm.nativeimage.builder;
    opens org.hibernate.cache.spi.entry;
    //  opens org.hibernate.query.criteria.internal.path;

    exports org.hibernate.cache.internal;
    exports org.hibernate.internal.util;
    exports org.hibernate.jpa.internal.util to
            org.hibernate.reactive;
    exports org.hibernate.boot.cfgxml.internal to
            org.hibernate.reactive;
    exports org.hibernate.bytecode.internal to
            org.hibernate.reactive,
            com.guicedee.persistence;
    exports org.hibernate.engine.config.internal to
            org.hibernate.reactive;
    exports org.hibernate.property.access.internal to
            org.hibernate.reactive;
    exports org.hibernate.tool.schema.internal.script to
            org.hibernate.reactive;
    exports org.hibernate.engine.jndi.internal to
            org.hibernate.reactive;
    exports org.hibernate.persister.internal to
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.dialect.internal to
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.batch.internal to
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.internal to
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.cursor.internal to
            org.hibernate.reactive;
    exports org.hibernate.service.internal to
            org.hibernate.reactive;
    exports org.hibernate.resource.transaction.internal to
            org.hibernate.reactive;
    exports org.hibernate.event.internal to
            org.hibernate.reactive;
    exports org.hibernate.service to
            org.hibernate.reactive;

    exports org.hibernate.internal to
            org.hibernate.reactive,
            org.jboss.logging;
    exports org.hibernate.type.descriptor.jdbc.internal to
            org.hibernate.reactive;
    exports org.hibernate.action.internal to
            org.hibernate.reactive;
    exports org.hibernate.boot.internal to
            org.hibernate.reactive;
    exports org.hibernate.type.descriptor.jdbc.spi to
            org.hibernate.reactive;
    exports org.hibernate.type.descriptor.jdbc to
            org.hibernate.reactive;
    exports org.hibernate.type.descriptor.java.spi to
            org.hibernate.reactive;
    exports org.hibernate.type.descriptor.sql.spi to
            org.hibernate.reactive;
    exports org.hibernate.type.spi to
            org.hibernate.reactive;
    exports org.hibernate.loader.ast.spi to
            org.hibernate.reactive;
    exports org.hibernate.sql.ast.spi to
            org.hibernate.reactive;
    exports org.hibernate.query.sqm.mutation.spi to
            org.hibernate.reactive;
    exports org.hibernate.sql.results.jdbc.spi to
            org.hibernate.reactive;
    exports org.hibernate.resource.beans.spi to
            org.hibernate.reactive;
    exports org.hibernate.tool.schema.spi to
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.mutation.spi to
            org.hibernate.reactive;
    exports org.hibernate.query.spi to
            org.hibernate.reactive;
    exports org.hibernate.engine.internal to
            org.hibernate.reactive;

    opens org.hibernate.engine.internal to
            org.hibernate.reactive;

    exports org.hibernate.query.sqm.internal to
            org.hibernate.reactive;
    exports org.hibernate.generator to
            org.hibernate.reactive;
    exports org.hibernate.sql.model to
            org.hibernate.reactive;
    exports org.hibernate.metamodel.spi to
            org.hibernate.reactive;
    exports org.hibernate.metamodel.mapping.internal to
            org.hibernate.reactive;
    exports org.hibernate.persister.collection.mutation to
            org.hibernate.reactive;
    exports org.hibernate.persister.entity.mutation to
            org.hibernate.reactive;



    exports org.hibernate.sql.model.internal to
            org.hibernate.reactive;
    exports org.hibernate.loader.ast.internal to
            org.hibernate.reactive;
    exports org.hibernate.sql.exec.spi to
            org.hibernate.reactive;

    exports org.hibernate.sql.results.graph.entity.internal to
            org.hibernate.reactive;
    exports org.hibernate.sql.results.graph.embeddable.internal to
            org.hibernate.reactive;
    exports org.hibernate.sql.results.graph to
            org.hibernate.reactive;
    exports org.hibernate.sql.results.jdbc.internal to
            org.hibernate.reactive;

    exports org.hibernate.sql.exec.internal to
            org.hibernate.reactive;
    exports org.hibernate.sql.results.internal.domain to
            org.hibernate.reactive;
    exports org.hibernate.sql.results.graph.collection.internal to
            org.hibernate.reactive;

    exports org.hibernate.sql.results.internal to
            org.hibernate.reactive;

    exports org.hibernate.query.hql.internal to
            org.hibernate.reactive;


    exports org.hibernate.sql.ast.internal to
            org.hibernate.reactive;
    exports org.hibernate.spi to
            org.hibernate.reactive;
    exports org.hibernate.query.sqm.spi to
            org.hibernate.reactive;

    exports org.hibernate.sql.results.spi to
            org.hibernate.reactive;
    exports org.hibernate.stat.spi to
            org.hibernate.reactive;
    exports org.hibernate.resource.jdbc.spi to
            org.hibernate.reactive;
    exports org.hibernate.tool.schema.internal to
            org.hibernate.reactive;
    exports org.hibernate.tool.schema.internal.exec to
            org.hibernate.reactive;
    exports org.hibernate.tool.schema.extract.spi to
            org.hibernate.reactive;
    exports org.hibernate.tool.schema.extract.internal to
            org.hibernate.reactive;
    exports org.hibernate.generator.values to
            org.hibernate.reactive;
    exports org.hibernate.generator.values.internal to
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.mutation to
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.mutation.internal to
            org.hibernate.reactive;
    exports org.hibernate.engine.jdbc.mutation.group to
            org.hibernate.reactive;
    opens org.hibernate.query.sql.internal to org.hibernate.reactive;
    exports org.hibernate.query.sql.internal to
            org.hibernate.reactive;
    exports org.hibernate.query.results to
            org.hibernate.reactive;
    exports org.hibernate.query.results.internal to
            org.hibernate.reactive;
    exports org.hibernate.sql.results.graph.internal to
            org.hibernate.reactive;

    // exports org.hibernate.reactive.loader.ast.internal to org.hibernate.reactive;
    exports org.hibernate.query.sqm to
            org.hibernate.reactive;
    exports org.hibernate.internal.util.collections;
    exports org.hibernate.loader.internal to
            org.hibernate.reactive;
    exports org.hibernate.query.internal to
            org.hibernate.reactive;
    exports org.hibernate.sql.results.graph.entity to
            org.hibernate.reactive;
    exports org.hibernate.graph to
            org.hibernate.reactive;
    exports org.hibernate.event.monitor.spi to
            org.hibernate.reactive;
    exports org.hibernate.proxy.map to
            org.hibernate.reactive;
    exports org.hibernate.query.sql.spi to
            org.hibernate.reactive;
    exports org.hibernate.internal.util.cache to
            org.hibernate.reactive;




    // exports org.hibernate.reactive.loader.ast.internal to org.hibernate.reactive;

    exports org.hibernate.engine.creation.internal to
            org.hibernate.reactive;

    opens org.hibernate.engine.creation.internal to
            org.hibernate.reactive;



    opens org.hibernate.dialect to
            org.jboss.logging;
    opens org.hibernate.engine.jdbc.env.internal to
            org.jboss.logging;
    opens org.hibernate.query to
            org.jboss.logging;
    opens org.hibernate.engine.jdbc.batch to
            org.jboss.logging;
    opens org.hibernate.bytecode.enhance.spi.interceptor to
            org.jboss.logging;
    opens org.hibernate.metamodel.mapping to
            org.jboss.logging;
    opens org.hibernate.query.hql to
            org.jboss.logging;

    // hibernate 7
    uses org.hibernate.boot.registry.selector.spi.NamedStrategyContributor;
    uses org.hibernate.resource.beans.container.spi.BeanContainer;
    uses org.hibernate.models.spi.ModelsContextProvider;
    uses org.hibernate.boot.scan.spi.ScanningProvider;

    // provides org.hibernate.engine.transaction.jta.platform.spi.JtaPlatformProvider with
    // org.hibernate.service.jta.platform.internal.BitronixJtaPlatform;
    uses org.hibernate.event.monitor.spi.EventMonitor;

    exports org.hibernate.bytecode.enhance.internal to
            org.hibernate.reactive;
    exports org.hibernate.dialect.lock.spi to
            org.hibernate.reactive;
    exports org.hibernate.dialect.type to
            org.hibernate.reactive;
    exports org.hibernate.loader to
            org.hibernate.reactive;
    exports org.hibernate.persister.state.spi to
            org.hibernate.reactive;
    exports org.hibernate.persister.state.internal to
            org.hibernate.reactive;

    uses org.hibernate.engine.jdbc.batch.spi.BatchBuilder;
    uses org.hibernate.stat.spi.StatisticsFactory;
    uses org.hibernate.engine.extension.spi.ExtensionIntegration;
}
```

## Usage

This artifact integrates the dependencies listed above. Use their upstream public APIs and the JPMS descriptor; it does not imply a new Guiced facade. Consult the source POM for shading, relocations, service merging and native resources.

## Declared API reference

Java public/protected declarations and public interface methods are parsed with the JDK compiler. This includes implementation types; package exports determine JPMS accessibility. Inherited and generated members are not expanded. Kotlin adapters retain their source and comments.

## ClassGraphScanner

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/com/guicedee/modules/services/hibernate/scan/ClassGraphScanner.java)

### ClassGraphScanner

```java
public ClassGraphScanner();
public ClassGraphScanner(IGuiceContext guiceContext);
@Override public ScanningResult scan(URL... boundaries);
@Override public ScanningResult jpaScan(ArchiveDescriptor root, JaxbPersistenceUnitImpl unit);
```

## ClassGraphScannerFactory

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/com/guicedee/modules/services/hibernate/scan/ClassGraphScannerFactory.java)

### ClassGraphScannerFactory

```java
@Override public Scanner builderScanner(ScanningContext context);
```

## ExplicitPersistenceScanner

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/com/guicedee/modules/services/hibernate/scan/ExplicitPersistenceScanner.java)

### ExplicitPersistenceScanner

```java
public static URI resourceAt(URL location, String path);
```

## JarFileBasedArchiveDescriptor

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/org/hibernate/boot/archive/internal/shade/JarFileBasedArchiveDescriptor.java)

### JarFileBasedArchiveDescriptor

```java
public JarFileBasedArchiveDescriptor(ArchiveDescriptorFactory archiveDescriptorFactory, URL archiveUrl, String entry);
public JarFileBasedArchiveDescriptor(ArchiveDescriptorFactory archiveDescriptorFactory, URL archiveUrl, String entry, IGuiceContext guiceContext);
@Override public void visitClassEntries(Consumer<ArchiveEntry> consumer);
@Override public ArchiveEntry findEntry(String path);
@Override public ArchiveDescriptor resolveJarFileReference(String reference);
```

## HbmMetadataSourceProcessorImpl

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/org/hibernate/boot/model/source/internal/hbm/shade/HbmMetadataSourceProcessorImpl.java)

### HbmMetadataSourceProcessorImpl

```java
public HbmMetadataSourceProcessorImpl(ManagedResources managedResources, MetadataBuildingContext rootBuildingContext);
public HbmMetadataSourceProcessorImpl(Collection<Binding<? extends JaxbBindableMappingDescriptor>> xmlBindings, MetadataBuildingContext rootBuildingContext);
@Override public void prepare();
@Override public void processTypeDefinitions();
@Override public void processQueryRenames();
@Override public void processNamedQueries();
@Override public void processAuxiliaryDatabaseObjectDefinitions();
@Override public void processFilterDefinitions();
@Override public void processFetchProfiles();
@Override public void processIdentifierGenerators();
@Override public void prepareForEntityHierarchyProcessing();
@Override public void processEntityHierarchies(Set<String> processedEntityNames);
@Override public void postProcessEntityHierarchies();
@Override public void processResultSetMappings();
@Override public void finishUp();
```

## ClassLoaderServiceLoading

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/org/hibernate/boot/models/internal/shade/ClassLoaderServiceLoading.java)

### ClassLoaderServiceLoading

```java
public ClassLoaderServiceLoading(ClassLoaderService classLoaderService);
@Override public <T> Class<T> classForName(String name);
@Override public <T> Class<T> findClassForName(String name);
@Override public URL locateResource(String resourceName);
@Override public <S> Collection<S> loadJavaServices(Class<S> serviceType);
```

## AggregatedClassLoader

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/org/hibernate/boot/registry/classloading/internal/shade/AggregatedClassLoader.java)

### AggregatedClassLoader

```java
public AggregatedClassLoader(LinkedHashSet<ClassLoader> orderedClassLoaderSet, TcclLookupPrecedence precedence);
@Override public Enumeration<URL> getResources(String name) throws IOException;
@Override protected URL findResource(String name);
@Override protected Class<?> findClass(String name) throws ClassNotFoundException;
```

## SingleIdEntityLoaderStandardImpl

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/org/hibernate/loader/ast/internal/shade/SingleIdEntityLoaderStandardImpl.java)

### SingleIdEntityLoaderStandardImpl

```java
public SingleIdEntityLoaderStandardImpl(EntityMappingType entityDescriptor, LoadQueryInfluencers loadQueryInfluencers);
protected SingleIdEntityLoaderStandardImpl(EntityMappingType entityDescriptor, LoadQueryInfluencers influencers, BiFunction<LockOptions, LoadQueryInfluencers, SingleIdLoadPlan<T>> loadPlanCreator);
@Override public T load(Object key, LockOptions lockOptions, Boolean readOnly, SharedSessionContractImplementor session);
@Override public T load(Object key, Object entityInstance, LockOptions lockOptions, Boolean readOnly, SharedSessionContractImplementor session);
@Internal public SingleIdLoadPlan<T> resolveLoadPlan(LockOptions lockOptions, LoadQueryInfluencers influencers);
```

## EntityInstantiatorPojoStandard

[Java source](https://github.com/GuicedEE/Services/blob/master/Hibernate/hibernate-core/src/main/java/org/hibernate/metamodel/internal/shade/EntityInstantiatorPojoStandard.java)

### EntityInstantiatorPojoStandard

```java
public EntityInstantiatorPojoStandard(EntityPersister persister, PersistentClass persistentClass, JavaType<?> javaType, AccessorFactory accessorFactory);
public EntityInstantiatorPojoStandard(EntityPersister persister, PersistentClass persistentClass, JavaType<?> javaType, IGuiceContext guiceContext);
protected static Constructor<?> resolveConstructor(Class<?> mappedPojoClass);
@Override public boolean canBeInstantiated();
@Override public Object instantiate();
```
