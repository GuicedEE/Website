package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;

@NgComponent("guicedee-guide-persistence")
@NgRoutable(path = "guides/persistence")
public class PersistenceGuidePage extends ConnectionGuide<PersistenceGuidePage> implements INgComponent<PersistenceGuidePage> {
    public PersistenceGuidePage() {
        var content = new WaStack<>();
        content.add(buildPersistenceSection());
        renderGuide(content);
    }

    private WaStack<?> buildPersistenceSection() {
        var content = new WaStack<>();

        addGuideSubheading(content, "Register the orders unit");
        content.add(richText("Add `com.guicedee:persistence`, declare `requires com.guicedee.persistence;` and include the PostgreSQL reactive driver. Add MyDatabaseModule alongside AppModule in the same `provides com.guicedee.client.services.lifecycle.IGuiceModule` clause. Match the unit name to your database properties and supply the URL and credentials at deployment.", "m"));
        content.add(sourceExample("DatabaseModule — wire your data source", """
                        public class MyDatabaseModule
                                extends DatabaseModule<MyDatabaseModule> {
                            @Override
                            protected String getPersistenceUnitName() {
                                return "orders";
                            }

                            @Override
                            protected ConnectionBaseInfo getConnectionBaseInfo(
                                    PersistenceUnitDescriptor unit, Properties properties) {
                                var connection = ConnectionBaseInfoFactory.createConnectionBaseInfo("postgresql");
                                connection.setReactive(true);
                                connection.setDefaultConnection(true);
                                return connection;
                            }
                        }""", """
                        class MyDatabaseModule : DatabaseModule<MyDatabaseModule>() {
                            override fun getPersistenceUnitName(): String {
                                return "orders"
                            }

                            override fun getConnectionBaseInfo(
                                    unit: PersistenceUnitDescriptor, properties: Properties): ConnectionBaseInfo {
                                return ConnectionBaseInfoFactory.createConnectionBaseInfo("postgresql").apply {
                                    setReactive(true)
                                    setDefaultConnection(true)
                                }
                            }
                        }"""));

        addGuideSubheading(content, "Read and write in a session");
        content.add(richText("Use the default factory for one database. Return the Uni to the caller so the session stays open until the operation finishes. Keep writes in a transaction and handle a missing ID before building the HTTP response.", "m"));
        content.add(sourceExample("Reactive queries with Mutiny", """
                        @Inject
                        private Mutiny.SessionFactory sessionFactory;

                        public Uni<Order> findById(String id) {
                            return sessionFactory.withSession(session ->
                                session.find(Order.class, id));
                        }

                        public Uni<List<Order>> findByStatus(String status, int page) {
                            return sessionFactory.withSession(session ->
                                session.createQuery(
                                    "FROM Order WHERE status = :status", Order.class)
                                    .setParameter("status", status)
                                    .setFirstResult((page - 1) * 20)
                                    .setMaxResults(20)
                                    .getResultList());
                        }

                        public Uni<Order> save(Order order) {
                            return sessionFactory.withTransaction(session ->
                                session.persist(order).replaceWith(order));
                        }""", """
                        @Inject
                        lateinit var sessionFactory: Mutiny.SessionFactory

                        fun findById(id: String): Uni<Order> {
                            return sessionFactory.withSession { session ->
                                session.find(Order::class.java, id) }
                        }

                        fun findByStatus(status: String?, page: Int): Uni<List<Order>> {
                            return sessionFactory.withSession { session ->
                                session.createQuery(
                                    "FROM Order WHERE status = :status", Order::class.java)
                                    .setParameter("status", status)
                                    .setFirstResult((page - 1) * 20)
                                    .setMaxResults(20)
                                    .getResultList() }
                        }

                        fun save(order: Order): Uni<Order> {
                            return sessionFactory.withTransaction { session ->
                                session.persist(order).replaceWith(order) }
                        }"""));

        addReactiveRepositories(content);

        addGuideSubheading(content, "Verify the database connection");
        content.add(richText("Save an order in a test database and read it back in a fresh session. Force a failure inside a second transaction and verify that the second row is absent. If a connection succeeds but the entity is unknown, check the unit name and entity package mapping.", "m"));
        var features = new WaGrid<>();
        features.setMinColumnSize("14rem");
        features.setGap(PageSize.Small);
        features.add(usageCardHtml(
                "Hibernate Reactive 5.1 CR3 and ORM 8 CR2",
                "Fully async with " + brandCode("Mutiny") + " " + brandCode("Uni") + "/" + brandCode("Multi") + ".",
                null,
                "Keep the session open through the asynchronous lookup. Test with both an existing and a missing identifier.",
                sourceUsage("return sessionFactory.withSession(session -> session.find(Order.class, id));",
                        "return sessionFactory.withSession { it.find(Order::class.java, id) }")));
        features.add(usageCardHtml(
                "DatabaseModule required",
                "Guiced creates the persistence unit from supplied properties, merged with "
                        + brandCode("persistence.xml") + " if provided.",
                null,
                "Return the persistence unit name from your DatabaseModule. Match it to the configured unit.",
                sourceUsage("@Override\nprotected String getPersistenceUnitName() { return \"orders\"; }",
                        "override fun getPersistenceUnitName(): String = \"orders\"")));
        features.add(usageCardHtml(
                "Multi-database",
                "Multiple " + brandCode("DatabaseModule") + " subclasses with " + brandCode("@Named") + " qualifiers.",
                null,
                "With named bindings for each unit, select the orders session factory explicitly.",
                sourceUsage("@Inject @Named(\"orders\")\nprivate Mutiny.SessionFactory factory;",
                        "@field:Inject @field:Named(\"orders\")\nprivate lateinit var factory: Mutiny.SessionFactory")));
        features.add(usageCardHtml(
                "ConnectionBaseInfoFactory",
                "Use " + brandCode("ConnectionBaseInfoFactory.createConnectionBaseInfo(\"postgresql\")")
                        + " — supports postgresql, mysql, sqlserver, oracle, db2.",
                null,
                "Select a database type in getConnectionBaseInfo. Configure the corresponding driver and supply connection settings separately.",
                sourceUsage("return ConnectionBaseInfoFactory.createConnectionBaseInfo(\"postgresql\");",
                        "return ConnectionBaseInfoFactory.createConnectionBaseInfo(\"postgresql\")")));
        features.add(usageCardHtml("Vert.x pool", "Pre-initialized connection pools on the event loop.", null,
                "Run a simple query through the configured Vert.x SQL pool to verify connectivity without blocking the event loop.",
                sourceUsage("return pool.query(\"SELECT 1\").execute();",
                        "return pool.query(\"SELECT 1\").execute()")));
        content.add(features);

        return guideStep("persistence", "find-hibernate-reactive-5-1-cr3-and-orm-8-cr2-with-mutiny",
                "Store and retrieve orders",
                "Configure the database in `DatabaseModule`. Use Hibernate Reactive with Mutiny to save orders and Jakarta Data repositories to sort and page them.", content);
    }

    private void addReactiveRepositories(WaStack<?> content) {
        addGuideSubheading(content, "Hibernate Reactive repositories with Jakarta Data");
        content.add(richText("Add `jakarta.data:jakarta.data-api` and configure `org.hibernate.orm:hibernate-processor` "
                + "at your Hibernate ORM version as an annotation processor. For Kotlin, use kapt. "
                + "In a named module, add `requires jakarta.data;`. Hibernate generates the repository implementation "
                + "`_OrderRepository` and the static metamodel `_Order` for your mapped `Order` entity.", "m"));
        content.add(sourceExample("OrderRepository.java — reactive finders", """
                import io.smallrye.mutiny.Uni;
                import jakarta.data.Limit;
                import jakarta.data.Sort;
                import jakarta.data.page.*;
                import jakarta.data.repository.Find;
                import jakarta.data.repository.Repository;
                import java.util.List;
                import org.hibernate.reactive.mutiny.Mutiny;

                @Repository
                public interface OrderRepository {
                    Mutiny.StatelessSession session();

                    @Find
                    Uni<List<Order>> limited(Limit limit, Sort<Order> sort);

                    @Find
                    Uni<Page<Order>> offset(PageRequest page, jakarta.data.Order<Order> order);

                    @Find
                    Uni<CursoredPage<Order>> keyed(PageRequest page, jakarta.data.Order<Order> order);
                }""", """
                import io.smallrye.mutiny.Uni
                import jakarta.data.Limit
                import jakarta.data.Order as SortOrder
                import jakarta.data.Sort
                import jakarta.data.page.*
                import jakarta.data.repository.Find
                import jakarta.data.repository.Repository
                import org.hibernate.reactive.mutiny.Mutiny

                @Repository
                interface OrderRepository {
                    fun session(): Mutiny.StatelessSession

                    @Find
                    fun limited(limit: Limit, sort: Sort<Order>): Uni<List<Order>>

                    @Find
                    fun offset(page: PageRequest, order: SortOrder<Order>): Uni<Page<Order>>

                    @Find
                    fun keyed(page: PageRequest, order: SortOrder<Order>): Uni<CursoredPage<Order>>
                }"""));
        content.add(richText("Create the repository inside `withStatelessSession` on the injected session factory. "
                + "Return the `Uni` so the session stays open until the query finishes. "
                + "Use `Limit` and `Sort` for a short list, or request a numbered page with a total count. "
                + "Page numbers start at one.", "m"));
        content.add(sourceExample("Type-safe sorting, limits and offset paging", """
                public Uni<List<Order>> firstTen() {
                    return sessionFactory.withStatelessSession(session ->
                        new _OrderRepository(session).limited(Limit.of(10), _Order.id.desc()));
                }

                public Uni<Page<Order>> page(long number) {
                    jakarta.data.Order<Order> sort = jakarta.data.Order.by(
                        _Order.status.asc(), _Order.id.asc());
                    return sessionFactory.withStatelessSession(session ->
                        new _OrderRepository(session).offset(PageRequest.ofPage(number, 20, true), sort));
                }""", """
                fun firstTen(): Uni<List<Order>> = sessionFactory.withStatelessSession { session ->
                    _OrderRepository(session).limited(Limit.of(10), _Order.id.desc())
                }

                fun page(number: Long): Uni<Page<Order>> {
                    val sort = SortOrder.by<Order>(_Order.status.asc(), _Order.id.asc())
                    return sessionFactory.withStatelessSession { session ->
                        _OrderRepository(session).offset(PageRequest.ofPage(number, 20, true), sort)
                    }
                }"""));
        addGuideSubheading(content, "Page with a stable cursor");
        content.add(richText("For key-based pagination, sort by status and then by unique ID. "
                + "If another order is inserted before the cursor, the next page still starts after the last status and ID you saw. "
                + "Keep the same sort and pass the returned page request in either direction.", "m"));
        content.add(sourceExample("Key-based pagination with forward and backward cursors", """
                public Uni<CursoredPage<Order>> browse(PageRequest request) {
                    jakarta.data.Order<Order> sort = jakarta.data.Order.by(
                        _Order.status.asc(), _Order.id.asc());
                    return sessionFactory.withStatelessSession(session ->
                        new _OrderRepository(session).keyed(request, sort));
                }

                // Start with browse(PageRequest.ofSize(20)).
                // If page.hasNext(), call browse(page.nextPageRequest()).
                // If page.hasPrevious(), call browse(page.previousPageRequest()).""", """
                fun browse(request: PageRequest): Uni<CursoredPage<Order>> {
                    val sort = SortOrder.by<Order>(_Order.status.asc(), _Order.id.asc())
                    return sessionFactory.withStatelessSession { session ->
                        _OrderRepository(session).keyed(request, sort)
                    }
                }

                // Start with browse(PageRequest.ofSize(20)).
                // If page.hasNext(), call browse(page.nextPageRequest()).
                // If page.hasPrevious(), call browse(page.previousPageRequest())."""));
    }
}
