package com.bibliotheque.dto.response;


import com.bibliotheque.domain.Enum.Role;
import lombok.Data;

@Data
public class BibliothecaireResponse {
    private Long id;
    private String nom;
    private String login;
    private Role role;
    private boolean actif;
}