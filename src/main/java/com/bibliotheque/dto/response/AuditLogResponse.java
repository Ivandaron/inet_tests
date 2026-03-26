package com.bibliotheque.dto.response;


import com.bibliotheque.domain.Enum.TypeAction;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditLogResponse {
    private Long id;
    private TypeAction action;
    private String entite;
    private Long entiteId;
    private String cniEmprunteur;
    private String details;
    private LocalDateTime dateAction;
    private String nomBibliothecaire;
}