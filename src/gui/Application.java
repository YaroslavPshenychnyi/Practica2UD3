package src.gui;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.HibernateException;
import src.app.*;

import java.util.function.Consumer;
import java.util.function.Function;


public class Application {

    private static volatile Application instance;

    private SessionFactory sessionFactory;

    private Application() {
    }

    public static Application getInstance() {
        if (instance == null) {
            synchronized (Application.class) {
                if (instance == null) {
                    instance = new Application();
                }
            }
        }
        return instance;
    }

    public synchronized void connect() {
        if (isConnected()) {
            return;
        }

        try {
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");

            //Зарегистрируйте здесь свои entity-классы (если нужно)
            configuration.addAnnotatedClass(Cliente.class);
            configuration.addAnnotatedClass(Producto.class);
            configuration.addAnnotatedClass(Proveedor.class);
            configuration.addAnnotatedClass(Pedido.class);
            configuration.addAnnotatedClass(LineaPedido.class);

            sessionFactory = configuration.buildSessionFactory();
        } catch (HibernateException e) {
            sessionFactory = null;
            throw new RuntimeException("Failed to initialize Hibernate SessionFactory", e);
        }
    }

    public synchronized void disconnect() {
        if (sessionFactory != null) {
            try {
                if (!sessionFactory.isClosed()) {
                    sessionFactory.close();
                }
            } catch (Exception ignored) {
            } finally {
                sessionFactory = null;
            }
        }
    }

    public boolean isConnected() {
        return sessionFactory != null && !sessionFactory.isClosed();
    }

    public Session openSession() {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected to the database. Call Application.connect() first.");
        }
        return sessionFactory.openSession();
    }

    public void executeInTransaction(Consumer<Session> action) {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected to the database. Call Application.connect() first.");
        }

        Transaction tx = null;
        try (Session session = openSession()) {
            tx = session.beginTransaction();
            action.accept(session);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public <T> T executeInTransaction(Function<Session, T> action) {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected to the database. Call Application.connect() first.");
        }

        Transaction tx = null;
        try (Session session = openSession()) {
            tx = session.beginTransaction();
            T result = action.apply(session);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public void shutdown() {
        disconnect();
    }
}
