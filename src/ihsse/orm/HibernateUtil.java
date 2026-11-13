package ihsse.orm;

import ihsse.db.Database;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.File;

public final class HibernateUtil {

    private static volatile SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            synchronized (HibernateUtil.class) {
                if (sessionFactory == null) {
                    sessionFactory = buildSessionFactory();
                }
            }
        }
        return sessionFactory;
    }

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();

            File file = new File("hibernate.cfg.xml");
            if (file.isFile()) {
                configuration.configure(file);
            } else {
                configuration.configure("hibernate.cfg.xml");
            }

            configuration.setProperty("hibernate.connection.url", Database.getUrl());
            configuration.setProperty("hibernate.connection.username", Database.getUser());
            configuration.setProperty("hibernate.connection.password", Database.getPassword());

            return configuration.buildSessionFactory();
        } catch (Throwable ex) {
            throw new ExceptionInInitializerError(
                    "Gagal membuat SessionFactory Hibernate: " + ex.getMessage());
        }
    }

    public static void shutdown() {
        SessionFactory factory = sessionFactory;
        if (factory != null) {
            factory.close();
            sessionFactory = null;
        }
    }
}
