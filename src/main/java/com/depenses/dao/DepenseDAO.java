package com.depenses.dao;

import com.depenses.model.Depense;
import com.depenses.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class DepenseDAO {

    public void sauvegarder(Depense d) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(d);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Depense> trouverParId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Depense.class, id));
        } finally {
            em.close();
        }
    }

    /**
     * Liste les dépenses avec filtres optionnels, pagination et tri.
     */
    public List<Depense> listerAvecFiltres(Long utilisateurId,
                                            Long categorieId,
                                            LocalDate dateDebut,
                                            LocalDate dateFin,
                                            Double montantMin,
                                            Double montantMax,
                                            String motCle,
                                            String tri,      // "date" ou "montant"
                                            int page,
                                            int taillePage) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                "SELECT d FROM Depense d JOIN FETCH d.categorie " +
                "WHERE d.utilisateur.id = :uid AND d.supprime = false");

            if (categorieId != null) jpql.append(" AND d.categorie.id = :cid");
            if (dateDebut != null)   jpql.append(" AND d.dateDepense >= :debut");
            if (dateFin != null)     jpql.append(" AND d.dateDepense <= :fin");
            if (montantMin != null)  jpql.append(" AND d.montant >= :mmin");
            if (montantMax != null)  jpql.append(" AND d.montant <= :mmax");
            if (motCle != null && !motCle.isBlank())
                                     jpql.append(" AND LOWER(d.description) LIKE :motcle");

            jpql.append(" ORDER BY ")
                .append("montant".equals(tri) ? "d.montant DESC" : "d.dateDepense DESC");

            TypedQuery<Depense> q = em.createQuery(jpql.toString(), Depense.class)
                .setParameter("uid", utilisateurId);

            if (categorieId != null) q.setParameter("cid", categorieId);
            if (dateDebut != null)   q.setParameter("debut", dateDebut);
            if (dateFin != null)     q.setParameter("fin", dateFin);
            if (montantMin != null)  q.setParameter("mmin", montantMin);
            if (montantMax != null)  q.setParameter("mmax", montantMax);
            if (motCle != null && !motCle.isBlank())
                q.setParameter("motcle", "%" + motCle.toLowerCase() + "%");

            return q.setFirstResult((page - 1) * taillePage)
                    .setMaxResults(taillePage)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public long compterAvecFiltres(Long utilisateurId, Long categorieId,
                                    LocalDate dateDebut, LocalDate dateFin,
                                    String motCle) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                "SELECT COUNT(d) FROM Depense d " +
                "WHERE d.utilisateur.id = :uid AND d.supprime = false");

            if (categorieId != null) jpql.append(" AND d.categorie.id = :cid");
            if (dateDebut != null)   jpql.append(" AND d.dateDepense >= :debut");
            if (dateFin != null)     jpql.append(" AND d.dateDepense <= :fin");
            if (motCle != null && !motCle.isBlank())
                                     jpql.append(" AND LOWER(d.description) LIKE :motcle");

            TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class)
                .setParameter("uid", utilisateurId);
            if (categorieId != null) q.setParameter("cid", categorieId);
            if (dateDebut != null)   q.setParameter("debut", dateDebut);
            if (dateFin != null)     q.setParameter("fin", dateFin);
            if (motCle != null && !motCle.isBlank())
                q.setParameter("motcle", "%" + motCle.toLowerCase() + "%");

            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    public void mettreAJour(Depense d) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(d);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** Suppression logique : on marque supprime = true */
    public void supprimer(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Depense d = em.find(Depense.class, id);
            if (d != null) {
                d.setSupprime(true);
                em.merge(d);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** Total des dépenses sur une période — pour le dashboard */
    public double totalParPeriode(Long utilisateurId, LocalDate debut, LocalDate fin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Double result = em.createQuery(
                "SELECT SUM(d.montant) FROM Depense d " +
                "WHERE d.utilisateur.id = :uid AND d.supprime = false " +
                "AND d.dateDepense BETWEEN :debut AND :fin",
                Double.class)
                .setParameter("uid", utilisateurId)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getSingleResult();
            return result != null ? result : 0.0;
        } finally {
            em.close();
        }
    }

    /** Totaux par catégorie — pour le camembert du dashboard */
    public List<Object[]> totalParCategorie(Long utilisateurId, LocalDate debut, LocalDate fin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT c.nom, c.couleur, SUM(d.montant) FROM Depense d " +
                "JOIN d.categorie c " +
                "WHERE d.utilisateur.id = :uid AND d.supprime = false " +
                "AND d.dateDepense BETWEEN :debut AND :fin " +
                "GROUP BY c.nom, c.couleur ORDER BY SUM(d.montant) DESC",
                Object[].class)
                .setParameter("uid", utilisateurId)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList();
        } finally {
            em.close();
        }
    }
}
