package com.depenses.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categorie")
@Getter @Setter @NoArgsConstructor
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 7)
    private String couleur = "#6c757d"; // Code HEX pour l'UI

    @Column(name = "est_defaut")
    private boolean estDefaut = false;

    // Relation : plusieurs catégories appartiennent à un utilisateur
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    public Categorie(String nom, String couleur, boolean estDefaut, Utilisateur utilisateur) {
        this.nom = nom;
        this.couleur = couleur;
        this.estDefaut = estDefaut;
        this.utilisateur = utilisateur;
    }
}
