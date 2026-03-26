package com.bibliotheque.dto.request;

import com.bibliotheque.domain.Enum.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class BibliothecaireRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le login est obligatoire")
    private String login;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String motDePasse;

    // Par défaut BIBLIOTHECAIRE, l'admin peut choisir ADMIN aussi
    private Role role = Role.BIBLIOTHECAIRE;
}