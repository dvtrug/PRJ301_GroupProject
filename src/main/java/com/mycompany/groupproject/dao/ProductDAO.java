package com.mycompany.groupproject.dao;

import com.mycompany.groupproject.model.Product;
import com.mycompany.groupproject.util.JpaUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class ProductDAO {

    public List<Product> getProducts(int firstResult, int maxResults) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Product p ORDER BY p.id", Product.class)
                    .setFirstResult(firstResult)
                    .setMaxResults(maxResults)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Product> getTop5Products() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Product p ORDER BY p.price DESC", Product.class)
                    .setMaxResults(5)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public long getTotalProductsCount() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(p) FROM Product p", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    public Product findByProductId(String productid) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Product> results = em.createQuery("SELECT p FROM Product p WHERE p.productid = :productid", Product.class)
                    .setParameter("productid", productid)
                    .getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally {
            em.close();
        }
    }

    public Product findById(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Product.class, id);
        } finally {
            em.close();
        }
    }

    public void insert(Product product) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(product);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(Product product) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(product);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Product product = em.find(Product.class, id);
            if (product != null) {
                em.remove(product);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
