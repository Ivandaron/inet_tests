package com.bibliotheque.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmpruntRequest {

    @NotBlank(message = "La CNI est obligatoire")
    private String cni;

    @NotNull(message = "L'identifiant du livre est obligatoire")
    private Long livreId;
}