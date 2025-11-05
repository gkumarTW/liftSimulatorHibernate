package com.example.hibernate.utility;

import com.example.hibernate.entity.Building;
import com.example.hibernate.entity.Lift;
import com.example.hibernate.entity.LiftRequest;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            return new Configuration()
                    .configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Building.class)
                    .addAnnotatedClass(Lift.class)
                    .addAnnotatedClass(LiftRequest.class)
                    .buildSessionFactory();
        } catch (Throwable ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}

