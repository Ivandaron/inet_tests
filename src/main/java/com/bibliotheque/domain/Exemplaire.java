package com.bibliotheque.domain;

import com.bibliotheque.domain.Enum.EtatExemplaire;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;


@Entity
@Table(name = "exemplaires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Exemplaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Numéro d'inventaire unique : généré automatiquement
     * depuis le titre du livre (ex: "AVE-001" pour L'Avare exemplaire 1).
     */
    @NotBlank
    @Column(name = "numero_inventaire", unique = true, nullable = false)
    private String numeroInventaire;

    /**
     * État physique de l'exemplaire.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EtatExemplaire etat = EtatExemplaire.BON;


    @Column(name = "est_emprunte", nullable = false)
    @Builder.Default
    private boolean estEmprunte = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;


    @Override
    public String toString() {
        return "Exemplaire{numero='" + numeroInventaire + "', emprunte=" + estEmprunte + "}";
    }
}

//id=" + id + ",