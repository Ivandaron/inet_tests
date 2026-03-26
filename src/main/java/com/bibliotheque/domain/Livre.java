package com.bibliotheque.domain;



import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente un livre dans la bibliothèque.
 * Un livre peut avoir plusieurs exemplaires physiques.
 */
@Entity
@Table(name = "livres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Column(nullable = false)
    private String titre;

    @NotBlank(message = "L'auteur est obligatoire")
    @Column(nullable = false)
    private String auteur;

    @Column(name = "date_publication")
    private LocalDate datePublication;

    @Column(columnDefinition = "TEXT")
    private String resume;


     // Nombre total d'exemplaires commandés pour ce livre.

    @Min(value = 1, message = "Le nombre d'exemplaires doit être au moins 1")
    @Column(name = "total_exemplaires", nullable = false)
    private int totalExemplaires;

    // Seuil minimal

    @Min(value = 0, message = "Le seuil minimal ne peut pas être négatif")
    @Column(name = "seuil_minimal", nullable = false)
    @Builder.Default
    private int seuilMinimal = 1;

    @Column(name = "est_supprime", nullable = false)
    @Builder.Default
    private boolean estSupprime = false;   // suppression logique

    /**
     * Relation vers les exemplaires physiques.
     * cascade ALL : la création d'un livre crée automatiquement ses exemplaires.
     */
    @OneToMany(mappedBy = "livre", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Exemplaire> exemplaires = new ArrayList<>();

    // -------------------------------------------------------
    // Méthodes utilitaires (calculées, pas stockées en DB)
    // -------------------------------------------------------

    /**
     * Retourne le nombre d'exemplaires actuellement disponibles (non empruntés).
     */
    @Transient
    public long getNombreDisponibles() {
        return exemplaires.stream()
                .filter(e -> !e.isEstEmprunte())
                .count();
    }

    /**
     * Vérifie si un emprunt est possible compte tenu du seuil minimal.
     */
    @Transient
    public boolean isPeutEtreEmprunte() {
        return getNombreDisponibles() > seuilMinimal;
    }

    @Override
    public String toString() {
        return "Livre{id=" + id + ", titre='" + titre + "', auteur='" + auteur + "'}";
    }
}