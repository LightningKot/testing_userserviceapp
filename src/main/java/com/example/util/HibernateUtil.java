package com.example.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.cfg.Configuration;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.util.Properties;

public class HibernateUtil {
    // Уберите final, чтобы можно было переинициализировать
    private static SessionFactory sessionFactory;

    // Инициализация при первом использовании
    private static SessionFactory buildSessionFactory() {
        try {
            // Создаем стандартный реестр сервисов из hibernate.cfg.xml
            StandardServiceRegistry standardRegistry =
                    new StandardServiceRegistryBuilder()
                            .configure("hibernate.cfg.xml")
                            .build();

            // Создаем метаданные из реестра сервисов
            Metadata metadata = new MetadataSources(standardRegistry)
                    .getMetadataBuilder()
                    .build();

            // Создаем SessionFactory
            return metadata.getSessionFactoryBuilder().build();

        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            sessionFactory = buildSessionFactory();
        }
        return sessionFactory;
    }

    // Переинициализация с кастомными параметрами для Testcontainers
    public static synchronized void reinitializeForTestContainer(String url, String username, String password) {
        shutdown(); // Закрываем предыдущую фабрику

        try {
            // Загружаем базовую конфигурацию
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");

            // Переопределяем настройки для Testcontainers
            Properties settings = new Properties();
            settings.putAll(configuration.getProperties()); // Копируем существующие настройки

            // Обновляем настройки подключения
            settings.setProperty("hibernate.connection.url", url);
            settings.setProperty("hibernate.connection.username", username);
            settings.setProperty("hibernate.connection.password", password);

            // Оптимизируем для тестов
            settings.setProperty("hibernate.hbm2ddl.auto", "create-drop");
            settings.setProperty("hibernate.show_sql", "false");
            settings.setProperty("hibernate.format_sql", "false");
            settings.setProperty("hibernate.use_sql_comments", "false");

            // Создаем реестр сервисов с обновленными настройками
            StandardServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(settings)
                    .build();

            // Создаем метаданные и фабрику сессий
            Metadata metadata = new MetadataSources(serviceRegistry)
                    .addAnnotatedClass(com.example.entity.User.class) // Явно добавляем entity классы
                    .getMetadataBuilder()
                    .build();

            sessionFactory = metadata.getSessionFactoryBuilder().build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to reinitialize Hibernate for Testcontainers", e);
        }
    }

    public static synchronized void reinitialize(String url, String username, String password) {
        shutdown();

        try {
            // Создаем стандартный реестр сервисов из hibernate.cfg.xml
            StandardServiceRegistry standardRegistry =
                    new StandardServiceRegistryBuilder()
                            .configure("hibernate.cfg.xml")
                            .build();

            // Создаем метаданные из реестра сервисов
            Metadata metadata = new MetadataSources(standardRegistry)
                    .getMetadataBuilder()
                    .build();

            // Создаем SessionFactory
//            return metadata.getSessionFactoryBuilder().build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to reinitialize Hibernate", e);
        }
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
        sessionFactory = null; // Разрешаем повторную инициализацию
    }
}