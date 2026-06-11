package com.depenses.service;

import com.depenses.dao.CategorieDAO;
import com.depenses.dao.UtilisateurDAO;
import com.depenses.exception.AccesInterditException;
import com.depenses.exception.ValidationException;
import com.depenses.model.Categorie;
import com.depenses.model.Utilisateur;

import java.util.List;

public class CategorieService {

    private final CategorieDAO   categorieDAO   = new CategorieDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public List<Categorie> lister(Long userId) {
        return categorieDAO.listerParUtilisateur(userId);
    }

    public Categorie ajouter(Long userId, String nom, String couleur) {
        if (nom == null || nom.isBlank())
            throw new ValidationException("Le nom de la catégorie est obligatoire.");

        Utilisateur user = utilisateurDAO.trouverParId(userId)
            .orElseThrow(() -> new ValidationException("Utilisateur introuvable."));

        Categorie c = new Categorie(nom, couleur != null ? couleur : "#6c757d", false, user);
        categorieDAO.sauvegarder(c);
        return c;
    }

    public Categorie renommer(Long categorieId, Long userId, String nouveauNom, String couleur) {
        if (nouveauNom == null || nouveauNom.isBlank())
            throw new ValidationException("Le nom est obligatoire.");

        Categorie c = categorieDAO.trouverParId(categorieId)
            .orElseThrow(() -> new ValidationException("Catégorie introuvable."));

        if (!c.getUtilisateur().getId().equals(userId))
            throw new AccesInterditException("Cette catégorie ne vous appartient pas.");

        c.setNom(nouveauNom);
        if (couleur != null && !couleur.isBlank()) c.setCouleur(couleur);
        categorieDAO.mettreAJour(c);
        return c;
    }

    public void supprimer(Long categorieId, Long userId) {
        Categorie c = categorieDAO.trouverParId(categorieId)
            .orElseThrow(() -> new ValidationException("Catégorie introuvable."));

        if (!c.getUtilisateur().getId().equals(userId))
            throw new AccesInterditException("Cette catégorie ne vous appartient pas.");

        // Empêcher la suppression si des dépenses utilisent cette catégorie
        long nbDepenses = categorieDAO.compterDepensesParCategorie(categorieId);
        if (nbDepenses > 0)
            throw new ValidationException(
                "Impossible de supprimer : " + nbDepenses +
                " dépense(s) utilisent cette catégorie. Reclassifiez-les d'abord.");

        categorieDAO.supprimer(categorieId);
    }
}
