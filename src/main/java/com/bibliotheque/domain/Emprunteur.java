package com.bibliotheque.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente une personne inscrite à la bibliothèque.
 * Identifiée de façon unique par son numéro de CNI.
 */
@Entity
@Table(name = "emprunteurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emprunteur {

    /**
     * La CNI sert de clé primaire naturelle : elle est unique et immuable.
     */
    @Id
    @Column(name = "cni", length = 20)
    private String cni;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(nullable = false)
    private String nom;

    @Email(message = "Format d'email invalide")
    @Column(unique = true)
    private String email;

    @Column(length = 20)
    private String telephone;

    /**
     * false = emprunteur suspendu (ne peut plus emprunter).
     * La suspension est impossible s'il a encore des emprunts en cours.
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;

    @Column(name = "date_inscription", nullable = false)
    @Builder.Default
    private LocalDate dateInscription = LocalDate.now();

    /**
     * Historique complet des emprunts de cet emprunteur.
     */
    @OneToMany(mappedBy = "emprunteur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Emprunt> emprunts = new ArrayList<>();

    // -------------------------------------------------------
    // Méthodes utilitaires
    // -------------------------------------------------------

    /**
     * Retourne les emprunts actuellement en cours (non retournés).
     */
    @Transient
    public List<Emprunt> getEmpruntsEnCours() {
        return emprunts.stream()
                .filter(e -> e.getDateRetourEffective() == null)
                .toList();
    }

    /**
     * Vérifie si l'emprunteur a au moins un retard (date prévue dépassée).
     */
    @Transient
    public boolean aDesRetards() {
        return emprunts.stream()
                .filter(e -> e.getDateRetourEffective() == null)
                .anyMatch(e -> e.getDateRetourPrevue().isBefore(LocalDate.now()));
    }

    @Override
    public String toString() {
        return "Emprunteur{cni='" + cni + "', nom='" + nom + "', actif=" + actif + "}";
    }
}