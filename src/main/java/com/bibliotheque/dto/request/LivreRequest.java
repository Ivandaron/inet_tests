package com.bibliotheque.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LivreRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    @NotBlank(message = "L'auteur est obligatoire")
    private String auteur;

    private LocalDate datePublication;

    private String resume;

    @Min(value = 1, message = "Au moins 1 exemplaire requis")
    private int totalExemplaires = 3;

    @Min(value = 0, message = "Le seuil ne peut pas être négatif")
    private int seuilMinimal = 1;
}