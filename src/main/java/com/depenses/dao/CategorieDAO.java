package com.depenses.dao;

import com.depenses.model.Categorie;
import com.depenses.model.Utilisateur;
import com.depenses.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class CategorieDAO {

    public void sauvegarder(Categorie c) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(c);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Categorie> listerParUtilisateur(Long utilisateurId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT c FROM Categorie c WHERE c.utilisateur.id = :uid ORDER BY c.nom",
                Categorie.class)
                .setParameter("uid", utilisateurId)
                .getResultList();
        } finally {
            em.close();
        }
    }

    public Optional<Categorie> trouverParId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Categorie.class, id));
        } finally {
            em.close();
        }
    }

    public void mettreAJour(Categorie c) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(c);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void supprimer(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Categorie c = em.find(Categorie.class, id);
            if (c != null) em.remove(c);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public long compterDepensesParCategorie(Long categorieId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT COUNT(d) FROM Depense d WHERE d.categorie.id = :cid AND d.supprime = false",
                Long.class)
                .setParameter("cid", categorieId)
                .getSingleResult();
        } finally {
            em.close();
        }
    }
}
