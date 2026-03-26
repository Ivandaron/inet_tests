package com.bibliotheque.domain;

import com.bibliotheque.domain.Enum.TypeAction;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Journal d'audit : enregistre chaque action significative dans le système.
 * Toutes les entrées sont en lecture seule après création (immuables).
 */
@Entity
@Table(name = "audit_logs",
        indexes = {
                @Index(name = "idx_audit_cni", columnList = "cni_emprunteur"),
                @Index(name = "idx_audit_date", columnList = "date_action"),
                @Index(name = "idx_audit_action", columnList = "action")
        })
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Type d'action effectuée.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeAction action;

    /**
     * Entité concernée : "livre", "exemplaire", "emprunt", "emprunteur".
     */
    @Column(nullable = false, length = 20)
    private String entite;

    /**
     * ID de l'entité concernée (Long pour livres/emprunts/exemplaires).
     */
    @Column(name = "entite_id")
    private Long entiteId;

    /**
     * CNI de l'emprunteur concerné (null si l'action ne concerne pas un emprunteur).
     */
    @Column(name = "cni_emprunteur", length = 20)
    private String cniEmprunteur;

    /**
     * Description lisible de l'action pour affichage dans l'interface.
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String details;

    @Column(name = "date_action", nullable = false)
    @Builder.Default
    private LocalDateTime dateAction = LocalDateTime.now();

    /**
     * Bibliothécaire ayant effectué l'action.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Bibliothecaire utilisateur;



    @Override
    public String toString() {
        return "AuditLog{id=" + id + ", action=" + action + ", entite='" + entite
                + "', date=" + dateAction + "}";
    }
}