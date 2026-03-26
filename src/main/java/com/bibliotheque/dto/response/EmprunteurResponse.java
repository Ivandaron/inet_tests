package com.bibliotheque.dto.response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmprunteurResponse {
    private String cni;
    private String nom;
    private String email;
    private String telephone;
    private boolean actif;
    private LocalDate dateInscription;
    private int nombreEmpruntsEnCours;
    private boolean aDesRetards;
}