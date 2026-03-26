package com.bibliotheque.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String nom;
    private String login;
    private String role;

    public JwtResponse(String token, Long id, String nom, String login, String role) {
        this.token = token;
        this.id = id;
        this.nom = nom;
        this.login = login;
        this.role = role;
    }
}