package com.bibliotheque.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class LivreResponse {
    private Long id;
    private String titre;
    private String auteur;
    private LocalDate datePublication;
    private String resume;
    private int totalExemplaires;
    private int seuilMinimal;
    private long nombreDisponibles;
    private boolean peutEtreEmprunte;
    private List<ExemplaireResponse> exemplaires;
}