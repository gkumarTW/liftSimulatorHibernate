package com.example.hibernate.dao;

import com.example.hibernate.entity.LiftBrand;
import com.example.hibernate.exceptions.DBException;
import com.example.hibernate.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class LiftBrandDAO {

    private static LiftBrandDAO instance;
    private final SessionFactory sessionFactory;

    private LiftBrandDAO() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    public static synchronized LiftBrandDAO getInstance() {
        if (instance == null) {
            instance = new LiftBrandDAO();
        }
        return instance;
    }

    // -------------------------------
    // CRUD Operations
    // -------------------------------

    public LiftBrand saveLiftBrand(LiftBrand brand) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(brand);
            tx.commit();
            return brand;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new DBException("Error saving LiftBrand", e);
        }
    }

    public LiftBrand getLiftBrandById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(LiftBrand.class, id);
        } catch (Exception e) {
            throw new DBException("Error fetching LiftBrand with ID: " + id, e);
        }
    }

    public List<LiftBrand> getAllLiftBrands() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from LiftBrand", LiftBrand.class).list();
        } catch (Exception e) {
            throw new DBException("Error fetching all LiftBrands", e);
        }
    }

    public void updateLiftBrand(LiftBrand updatedBrand) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.merge(updatedBrand);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new DBException("Error updating LiftBrand", e);
        }
    }

    public void deleteLiftBrandById(int id) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            LiftBrand brand = session.get(LiftBrand.class, id);
            if (brand != null) {
                session.remove(brand);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new DBException("Error deleting LiftBrand with ID: " + id, e);
        }
    }

    // -------------------------------
    // Custom Query Methods
    // -------------------------------

    public LiftBrand getBrandByName(String brandName) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "from LiftBrand b where b.brand = :brandName", LiftBrand.class)
                    .setParameter("brandName", brandName)
                    .uniqueResult();
        } catch (Exception e) {
            throw new DBException("Error fetching brand by name: " + brandName, e);
        }
    }

    public List<LiftBrand> findBrandsByCapacityLimitAbove(int limit) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "from LiftBrand b where b.totalCapacityLimit > :limit", LiftBrand.class)
                    .setParameter("limit", limit)
                    .list();
        } catch (Exception e) {
            throw new DBException("Error fetching brands with capacity above: " + limit, e);
        }
    }

    // -------------------------------
    // Additional Helper Methods
    // -------------------------------

    private void printExceptionMessage(String methodName) {
        System.err.println("[ERROR] Exception in LiftBrandDAO -> " + methodName);
    }

    public int getTotalCapacityLimitById(int brandId) {
        try {
            LiftBrand brandEntity = getLiftBrandById(brandId);
            return (brandEntity != null) ? brandEntity.getTotalCapacityLimit() : -1;
        } catch (Exception e) {
            printExceptionMessage("getTotalCapacityLimitById");
            return -1;
        }
    }

    public long getBoardingTimeMs(int brandId) {
        try {
            LiftBrand brandEntity = getLiftBrandById(brandId);
            return (brandEntity != null) ? brandEntity.getBoardingTimeMs() : -1;
        } catch (Exception e) {
            printExceptionMessage("getBoardingTimeMs");
            return -1;
        }
    }

    public long getFloorTravelTimeMs(int brandId) {
        try {
            LiftBrand brandEntity = getLiftBrandById(brandId);
            return (brandEntity != null) ? brandEntity.getFloorTravelTimeMs() : -1;
        } catch (Exception e) {
            printExceptionMessage("getFloorTravelTimeMs");
            return -1;
        }
    }

    public String getBrandById(int brandId) {
        try {
            LiftBrand brandEntity = getLiftBrandById(brandId);
            return (brandEntity != null) ? brandEntity.getBrand() : null;
        } catch (Exception e) {
            printExceptionMessage("getBrandById");
            return null;
        }
    }

    public int[] getBrandIds() {
        try {
            List<LiftBrand> brands = getAllLiftBrands();
            return brands.stream().mapToInt(LiftBrand::getId).toArray();
        } catch (Exception e) {
            printExceptionMessage("getBrandIds");
            return new int[0];
        }
    }
}
