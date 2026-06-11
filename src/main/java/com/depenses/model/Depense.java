package com.depenses.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "depense")
@Getter @Setter @NoArgsConstructor
public class Depense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private double montant;

    @Column(name = "date_depense", nullable = false)
    private LocalDate dateDepense = LocalDate.now();

    @Column(nullable = false, length = 255)
    private String description;

    @Column(length = 150)
    private String lieu;

    @Column(name = "moyen_paiement", length = 50)
    private String moyenPaiement; // carte, espèces, mobile money...

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();

    // Suppression logique : la dépense n'est pas vraiment supprimée
    @Column(name = "supprime")
    private boolean supprime = false;

    // Relation : plusieurs dépenses appartiennent à un utilisateur
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    // Relation : plusieurs dépenses appartiennent à une catégorie
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id", nullable = false)
    private Categorie categorie;

    public Depense(double montant, LocalDate date, String description,
                   String lieu, String moyenPaiement,
                   Utilisateur utilisateur, Categorie categorie) {
        this.montant = montant;
        this.dateDepense = date;
        this.description = description;
        this.lieu = lieu;
        this.moyenPaiement = moyenPaiement;
        this.utilisateur = utilisateur;
        this.categorie = categorie;
        this.dateCreation = LocalDateTime.now();
    }
}
