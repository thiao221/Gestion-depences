package com.depenses.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "utilisateur",
       uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Getter @Setter @NoArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse; // Stocké haché avec BCrypt

    @Column(name = "nom_affichage", length = 100)
    private String nomAffichage;

    @Column(length = 10)
    private String devise = "CFA";

    @Column(name = "date_inscription")
    private LocalDateTime dateInscription = LocalDateTime.now();

    @Column(name = "token_reset", length = 100)
    private String tokenReset; // Pour réinitialisation mot de passe

    public Utilisateur(String email, String motDePasse, String nomAffichage) {
        this.email = email;
        this.motDePasse = motDePasse;
        this.nomAffichage = nomAffichage;
        this.dateInscription = LocalDateTime.now();
    }
}
