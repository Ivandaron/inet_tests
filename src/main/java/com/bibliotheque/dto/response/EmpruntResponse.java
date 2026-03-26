package com.bibliotheque.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class EmpruntResponse {
    private Long id;
    private String numeroInventaire;
    private String titreLivre;
    private String nomEmprunteur;
    private String cniEmprunteur;
    private String nomBibliothecaire;
    private LocalDateTime dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDateTime dateRetourEffective;
    private boolean enCours;
    private boolean enRetard;
}