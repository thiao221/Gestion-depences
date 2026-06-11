package com.depenses.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Fournit un EntityManagerFactory singleton pour toute l'application.
 * L'EntityManagerFactory est coûteux à créer — on n'en crée qu'un seul.
 * L'EntityManager, lui, est créé à chaque requête (léger, non thread-safe).
 */
public class JPAUtil {

    private static EntityManagerFactory emf;

    static {
        try {
            emf = Persistence.createEntityManagerFactory("depensesPU");
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Impossible de créer l'EntityManagerFactory : " + e.getMessage());
        }
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
