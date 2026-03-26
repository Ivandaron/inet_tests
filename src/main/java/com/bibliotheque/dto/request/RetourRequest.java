package com.bibliotheque.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RetourRequest {

    @NotNull(message = "L'identifiant de l'emprunt est obligatoire")
    private Long empruntId;
}