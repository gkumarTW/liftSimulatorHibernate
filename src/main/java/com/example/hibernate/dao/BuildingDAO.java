package com.example.hibernate.dao;

import com.example.hibernate.entity.Building;
import com.example.hibernate.utility.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class BuildingDAO {

    // Singleton instance
    private static BuildingDAO instance;
    private static SessionFactory sessionFactory;

    private BuildingDAO(SessionFactory factory) {
        sessionFactory = factory;
    }

    // Singleton accessor
    public static synchronized BuildingDAO getInstance() {
        if (instance == null) {
            instance = new BuildingDAO(HibernateUtil.getSessionFactory());
        }
        return instance;
    }

    // -------------------------------
    // CRUD Operations
    // -------------------------------

    public void saveBuilding(Building building) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(building);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public Building getBuildingById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Building.class, id);
        }
    }

    public List<Building> getAllBuildings() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from Building", Building.class).list();
        }
    }

    public void updateBuilding(Building updatedBuilding) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.merge(updatedBuilding);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void deleteBuildingById(int id) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            Building building = session.get(Building.class, id);
            if (building != null) {
                session.remove(building);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // -------------------------------
    // Custom Queries
    // -------------------------------

    public List<Building> getBuildingsByLiftCount(int liftCount) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "from Building b where b.noOfLifts = :count", Building.class)
                    .setParameter("count", liftCount)
                    .list();
        }
    }

    public void updateLiftCount(int buildingId, int newCount) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            Building building = session.get(Building.class, buildingId);
            if (building != null) {
                building.setNoOfLifts(newCount);
                session.merge(building);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // -------------------------------
    // Additional DAO Helper Methods
    // -------------------------------

    public boolean insertBuildingData(int minFloor, int maxFloor, int noOfLifts) {
        Building building = new Building(minFloor, maxFloor, noOfLifts);

        try {
            this.saveBuilding(building);
            return true;
        } catch (Exception e) {
            System.out.println("Exception at insertBuildingData method!!!!!");
            e.printStackTrace();
            return false;
        }
    }

    public int getMaxFloorById(int buildingId) {
        Building building = this.getBuildingById(buildingId);

        if (building != null) {
            return building.getMaxFloor();
        } else {
            System.out.println("No building found with ID: " + buildingId);
            return -1;
        }
    }
}
