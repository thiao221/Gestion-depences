package com.depenses.service;

import com.depenses.dao.CategorieDAO;
import com.depenses.dao.DepenseDAO;
import com.depenses.dao.UtilisateurDAO;
import com.depenses.exception.AccesInterditException;
import com.depenses.exception.ValidationException;
import com.depenses.model.Categorie;
import com.depenses.model.Depense;
import com.depenses.model.Utilisateur;

import java.time.LocalDate;
import java.util.List;

public class DepenseService {

    private final DepenseDAO     depenseDAO     = new DepenseDAO();
    private final CategorieDAO   categorieDAO   = new CategorieDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public Depense ajouter(Long userId, double montant, LocalDate date,
                           String description, Long categorieId,
                           String lieu, String moyenPaiement) {
        // Règles métier
        if (montant <= 0)
            throw new ValidationException("Le montant doit être strictement supérieur à 0.");
        if (description == null || description.isBlank())
            throw new ValidationException("La description est obligatoire.");
        if (date == null)
            throw new ValidationException("La date est obligatoire.");
        if (categorieId == null)
            throw new ValidationException("La catégorie est obligatoire.");

        Utilisateur user = utilisateurDAO.trouverParId(userId)
            .orElseThrow(() -> new ValidationException("Utilisateur introuvable."));

        Categorie categorie = categorieDAO.trouverParId(categorieId)
            .orElseThrow(() -> new ValidationException("Catégorie introuvable."));

        // Vérifier que la catégorie appartient bien à cet utilisateur
        if (!categorie.getUtilisateur().getId().equals(userId))
            throw new AccesInterditException("Cette catégorie ne vous appartient pas.");

        Depense d = new Depense(montant, date, description, lieu, moyenPaiement, user, categorie);
        depenseDAO.sauvegarder(d);
        return d;
    }

    public List<Depense> lister(Long userId, Long categorieId,
                                 LocalDate dateDebut, LocalDate dateFin,
                                 Double montantMin, Double montantMax,
                                 String motCle, String tri,
                                 int page, int taillePage) {
        return depenseDAO.listerAvecFiltres(
            userId, categorieId, dateDebut, dateFin,
            montantMin, montantMax, motCle, tri, page, taillePage);
    }

    public long compter(Long userId, Long categorieId,
                        LocalDate dateDebut, LocalDate dateFin, String motCle) {
        return depenseDAO.compterAvecFiltres(userId, categorieId, dateDebut, dateFin, motCle);
    }

    public Depense modifier(Long depenseId, Long userId, double montant,
                             LocalDate date, String description, Long categorieId,
                             String lieu, String moyenPaiement) {
        Depense d = depenseDAO.trouverParId(depenseId)
            .orElseThrow(() -> new ValidationException("Dépense introuvable."));

        // Sécurité : vérifier que la dépense appartient à l'utilisateur
        if (!d.getUtilisateur().getId().equals(userId))
            throw new AccesInterditException("Cette dépense ne vous appartient pas.");

        if (montant <= 0)
            throw new ValidationException("Le montant doit être supérieur à 0.");
        if (description == null || description.isBlank())
            throw new ValidationException("La description est obligatoire.");

        Categorie cat = categorieDAO.trouverParId(categorieId)
            .orElseThrow(() -> new ValidationException("Catégorie introuvable."));
        if (!cat.getUtilisateur().getId().equals(userId))
            throw new AccesInterditException("Cette catégorie ne vous appartient pas.");

        d.setMontant(montant);
        d.setDateDepense(date);
        d.setDescription(description);
        d.setCategorie(cat);
        d.setLieu(lieu);
        d.setMoyenPaiement(moyenPaiement);
        depenseDAO.mettreAJour(d);
        return d;
    }

    public void supprimer(Long depenseId, Long userId) {
        Depense d = depenseDAO.trouverParId(depenseId)
            .orElseThrow(() -> new ValidationException("Dépense introuvable."));

        if (!d.getUtilisateur().getId().equals(userId))
            throw new AccesInterditException("Cette dépense ne vous appartient pas.");

        depenseDAO.supprimer(depenseId);
    }

    public Depense trouverParId(Long depenseId, Long userId) {
        Depense d = depenseDAO.trouverParId(depenseId)
            .orElseThrow(() -> new ValidationException("Dépense introuvable."));
        if (!d.getUtilisateur().getId().equals(userId))
            throw new AccesInterditException("Accès refusé.");
        return d;
    }
}
