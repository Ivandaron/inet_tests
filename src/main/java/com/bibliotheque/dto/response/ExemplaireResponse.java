package com.bibliotheque.dto.response;


import com.bibliotheque.domain.Enum.EtatExemplaire;
import lombok.Data;

@Data
public class ExemplaireResponse {
    private Long id;
    private String numeroInventaire;
    private EtatExemplaire etat;
    private boolean estEmprunte;
}