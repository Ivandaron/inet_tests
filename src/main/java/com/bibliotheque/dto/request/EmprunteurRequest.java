package com.bibliotheque.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class EmprunteurRequest {

    @NotBlank(message = "Le numéro CNI est obligatoire")
    private String cni;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @Email(message = "Format email invalide")
    private String email;

    private String telephone;
}