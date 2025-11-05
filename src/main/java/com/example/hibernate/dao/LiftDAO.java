package com.example.hibernate.dao;

import com.example.hibernate.entity.Lift;
import com.example.hibernate.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class LiftDAO {

    private static LiftDAO instance;
    private static SessionFactory sessionFactory;

    private LiftDAO(SessionFactory factory) {
        sessionFactory = factory;
    }

    public static synchronized LiftDAO getInstance() {
        if (instance == null) {
            instance = new LiftDAO(HibernateUtil.getSessionFactory());
        }
        return instance;
    }

    // Example DAO methods
    public void saveLift(Lift lift) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(lift);
            tx.commit();
        }
    }

    public Lift getLiftById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Lift.class, id);
        }
    }

    public List<Lift> getAllLifts() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from Lift", Lift.class).list();
        }
    }
}
