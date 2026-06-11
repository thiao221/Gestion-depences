package com.depenses.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.depenses.dao.CategorieDAO;
import com.depenses.dao.UtilisateurDAO;
import com.depenses.exception.ValidationException;
import com.depenses.model.Categorie;
import com.depenses.model.Utilisateur;

import java.util.List;
import java.util.Optional;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final CategorieDAO   categorieDAO   = new CategorieDAO();

    // Catégories créées automatiquement à l'inscription
    private static final List<String[]> CATEGORIES_DEFAUT = List.of(
        new String[]{"Transport",      "#0d6efd"},
        new String[]{"Nourriture",     "#198754"},
        new String[]{"Loyer",          "#6f42c1"},
        new String[]{"Divertissement", "#fd7e14"},
        new String[]{"Santé",          "#dc3545"},
        new String[]{"Shopping",       "#20c997"},
        new String[]{"Autres",         "#6c757d"}
    );

    public Utilisateur inscrire(String email, String motDePasse,
                                String nomAffichage) {
        // Validation
        if (email == null || email.isBlank())
            throw new ValidationException("L'email est obligatoire.");
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            throw new ValidationException("Format d'email invalide.");
        if (motDePasse == null || motDePasse.length() < 6)
            throw new ValidationException("Le mot de passe doit contenir au moins 6 caractères.");
        if (utilisateurDAO.emailExiste(email))
            throw new ValidationException("Cet email est déjà utilisé.");

        // Hachage du mot de passe avec BCrypt (coût 12)
        String hashMotDePasse = BCrypt.withDefaults()
            .hashToString(12, motDePasse.toCharArray());

        Utilisateur user = new Utilisateur(email, hashMotDePasse, nomAffichage);
        utilisateurDAO.sauvegarder(user);

        // Créer les catégories par défaut
        for (String[] cat : CATEGORIES_DEFAUT) {
            categorieDAO.sauvegarder(
                new Categorie(cat[0], cat[1], true, user));
        }

        return user;
    }

    public Utilisateur connecter(String email, String motDePasse) {
        if (email == null || motDePasse == null)
            throw new ValidationException("Email et mot de passe requis.");

        Optional<Utilisateur> opt = utilisateurDAO.trouverParEmail(email);
        if (opt.isEmpty())
            throw new ValidationException("Email ou mot de passe incorrect.");

        Utilisateur user = opt.get();
        BCrypt.Result result = BCrypt.verifyer()
            .verify(motDePasse.toCharArray(), user.getMotDePasse());

        if (!result.verified)
            throw new ValidationException("Email ou mot de passe incorrect.");

        return user;
    }

    public void mettreAJourProfil(Long userId, String nomAffichage, String devise) {
        Utilisateur user = utilisateurDAO.trouverParId(userId)
            .orElseThrow(() -> new ValidationException("Utilisateur introuvable."));
        if (nomAffichage != null && !nomAffichage.isBlank())
            user.setNomAffichage(nomAffichage);
        if (devise != null && !devise.isBlank())
            user.setDevise(devise);
        utilisateurDAO.mettreAJour(user);
    }
}
