package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class SessionFactoryProvider {

    private static final SessionFactory SESSION_FACTORY =
            new Configuration().configure().buildSessionFactory();

    private SessionFactoryProvider() {
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }
}