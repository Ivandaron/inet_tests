package com.bibliotheque.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Représente une transaction d'emprunt : lien entre un Emprunteur et un Exemplaire.
 * La durée standard est de 15 jours (configurable).
 */
@Entity
@Table(name = "emprunts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exemplaire_id", nullable = false)
    private Exemplaire exemplaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emprunteur_cni", nullable = false)
    private Emprunteur emprunteur;

    /**
     * Bibliothécaire ayant créé cet emprunt (traçabilité).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cree_par_id", nullable = false)
    private Bibliothecaire creePar;

    @Column(name = "date_emprunt", nullable = false)
    @Builder.Default
    private LocalDateTime dateEmprunt = LocalDateTime.now();

    /**
     * Date de retour attendue = date_emprunt + 15 jours.
     * Calculée et fixée à la création de l'emprunt.
     */
    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    /**
     * Null tant que le livre n'est pas retourné.
     * Non-null = retour effectué.
     */
    @Column(name = "date_retour_effective")
    private LocalDateTime dateRetourEffective;

    // -------------------------------------------------------
    // Méthodes utilitaires
    // -------------------------------------------------------

    /**
     * true si l'emprunt est encore actif (pas encore retourné).
     */
    @Transient
    public boolean isEnCours() {
        return dateRetourEffective == null;
    }

    /**
     * true si le livre est en retard (date prévue dépassée et pas encore retourné).
     */
    @Transient
    public boolean isEnRetard() {
        return isEnCours() && dateRetourPrevue.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        return "Emprunt{id=" + id + ", exemplaire=" + exemplaire.getNumeroInventaire()
                + ", emprunteur=" + emprunteur.getCni() + ", enCours=" + isEnCours() + "}";
    }
}