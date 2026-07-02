package com.mycompany.groupproject.listener;

import com.mycompany.groupproject.model.User;
import com.mycompany.groupproject.model.Supplier;
import com.mycompany.groupproject.model.Product;
import com.mycompany.groupproject.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.Date;

@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        EntityManager em = null;
        try {
            em = JpaUtil.getEntityManager();
            if (em == null) {
                System.err.println("CRITICAL ERROR: Cannot connect to database. Please check SQL Server and persistence.xml");
                return;
            }
            em.getTransaction().begin();

            // Check if data exists
            Long userCount = em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
            if (userCount == 0) {
                // Seed Users (1 = Manager, 2 = Staff, 3 = Guest)
                User manager = new User("manager", "123456", 1);
                User staff = new User("staff", "123456", 2);
                User guest = new User("guest", "123456", 3);

                em.persist(manager);
                em.persist(staff);
                em.persist(guest);

                // Seed Suppliers
                Supplier supplier1 = new Supplier("Apple Inc.");
                Supplier supplier2 = new Supplier("Samsung Electronics");

                em.persist(supplier1);
                em.persist(supplier2);

                // Seed Products
                Product p1 = new Product("P001", "iPhone 15 Pro", 999.0f, supplier1, new Date(), new Date(), "manager");
                Product p2 = new Product("P002", "iPhone 14", 799.0f, supplier1, new Date(), new Date(), "manager");
                Product p3 = new Product("P003", "Galaxy S24", 899.0f, supplier2, new Date(), new Date(), "staff");
                Product p4 = new Product("P004", "MacBook Pro", 1999.0f, supplier1, new Date(), new Date(), "manager");
                Product p5 = new Product("P005", "Galaxy Book 3", 1299.0f, supplier2, new Date(), new Date(), "staff");
                Product p6 = new Product("P006", "iPad Air", 599.0f, supplier1, new Date(), new Date(), "manager");

                em.persist(p1);
                em.persist(p2);
                em.persist(p3);
                em.persist(p4);
                em.persist(p5);
                em.persist(p6);
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JpaUtil.shutdown();
    }
}
