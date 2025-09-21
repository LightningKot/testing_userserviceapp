package test;

import com.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class AbstractIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("mydatabase")
            .withUsername("postgres")
            .withPassword("qwe123");

    @BeforeAll
    static void setupHibernate() {
        // Ждем пока контейнер будет готов
        if (!postgres.isRunning()) {
            postgres.start();
        }

        // Конфигурируем Hibernate для использования контейнера
        HibernateUtil.reinitializeForTestContainer(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
        );
    }

    @BeforeEach
    void clearDatabase() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                session.createQuery("DELETE FROM User").executeUpdate();
                // Добавьте другие entity
//                session.createQuery("DELETE FROM OtherEntity").executeUpdate();

                transaction.commit();
            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }
}