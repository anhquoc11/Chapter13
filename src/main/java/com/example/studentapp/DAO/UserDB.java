package com.example.studentapp.DAO;

import com.example.studentapp.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class UserDB {

    public static int insert(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(user);
            trans.commit();
            return 1;
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            e.printStackTrace();
            return 0;
        } finally {
            em.close();
        }
    }

    public static int update(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(user);
            trans.commit();
            return 1;
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            e.printStackTrace();
            return 0;
        } finally {
            em.close();
        }
    }

    public static int delete(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            User managed = em.find(User.class, user.getEmail());
            if (managed != null) {
                em.remove(managed);
            }
            trans.commit();
            return managed != null ? 1 : 0;
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            e.printStackTrace();
            return 0;
        } finally {
            em.close();
        }
    }

    public static User selectUser(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(User.class, email);
        }
    }

    public static boolean emailExists(String email) {
        return selectUser(email) != null;
    }
}
