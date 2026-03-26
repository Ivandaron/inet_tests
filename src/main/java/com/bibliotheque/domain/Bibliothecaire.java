package com.bibliotheque.domain;

import com.bibliotheque.domain.Enum.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un bibliothécaire (utilisateur du système).
 * Ses credentials sont utilisés pour l'authentification JWT.
 */
@Entity
@Table(name = "bibliothecaires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bibliothecaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String nom;


    @NotBlank
    @Column(unique = true, nullable = false)
    private String login;


    @NotBlank
    @Column(nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Role  role = Role.BIBLIOTHECAIRE;

    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;

    @OneToMany(mappedBy = "creePar", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Emprunt> empruntsCreees = new ArrayList<>();

    @OneToMany(mappedBy = "utilisateur", fetch = FetchType.LAZY)
    @Builder.Default
    private List<AuditLog> auditLogs = new ArrayList<>();



    @Override
    public String toString() {
        return "Bibliothecaire{id=" + id + ", nom='" + nom + "', login='" + login + "', role=" + role + "}";
    }
}