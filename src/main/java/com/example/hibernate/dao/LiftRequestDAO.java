package com.example.hibernate.dao;

import com.example.hibernate.entity.LiftRequest;
import com.example.hibernate.enums.LiftRequestStatus;
import com.example.hibernate.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class LiftRequestDAO {

    // Singleton instance
    private static LiftRequestDAO instance;
    private static SessionFactory sessionFactory;

    private LiftRequestDAO(SessionFactory factory) {
        sessionFactory = factory;
    }

    // Singleton accessor
    public static synchronized LiftRequestDAO getInstance(SessionFactory factory) {
        if (instance == null) {
            instance = new LiftRequestDAO(HibernateUtil.getSessionFactory());
        }
        return instance;
    }

    // ------------------------------------
    // CRUD Operations
    // ------------------------------------

    public void saveLiftRequest(LiftRequest request) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(request);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public LiftRequest getLiftRequestById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(LiftRequest.class, id);
        }
    }

    public List<LiftRequest> getAllLiftRequests() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from LiftRequest", LiftRequest.class).list();
        }
    }

    public void updateLiftRequest(LiftRequest updatedRequest) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.merge(updatedRequest);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void deleteLiftRequestById(int id) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            LiftRequest request = session.get(LiftRequest.class, id);
            if (request != null) {
                session.remove(request);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // ------------------------------------
    // Custom Query Methods
    // ------------------------------------

    public List<LiftRequest> getRequestsByLiftId(int liftId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "from LiftRequest r where r.lift.id = :liftId", LiftRequest.class)
                    .setParameter("liftId", liftId)
                    .list();
        }
    }

    public List<LiftRequest> getRequestsByStatus(String status) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "from LiftRequest r where r.status = :status", LiftRequest.class)
                    .setParameter("status", status)
                    .list();
        }
    }

    public List<LiftRequest> getPendingRequestsForLift(int liftId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "from LiftRequest r where r.lift.id = :liftId and r.status = 'PENDING'", LiftRequest.class)
                    .setParameter("liftId", liftId)
                    .list();
        }
    }

    public void updateRequestStatus(int requestId, LiftRequestStatus newStatus) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            LiftRequest request = session.get(LiftRequest.class, requestId);
            if (request != null) {
                request.setStatus(newStatus);
                session.merge(request);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }
}
