package com.bibliotheque.service;

import com.bibliotheque.domain.AuditLog;

import com.bibliotheque.domain.Bibliothecaire;
import com.bibliotheque.domain.Enum.TypeAction;
import com.bibliotheque.dto.response.AuditLogResponse;
import com.bibliotheque.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gère la traçabilité de toutes les actions dans le système.
 * Appelé par les autres services après chaque action significative.
 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    // -------------------------------------------------------
    // Enregistrement d'une action
    // -------------------------------------------------------

    @Transactional
    public void log(TypeAction action, String entite, Long entiteId,
                    String cniEmprunteur, String details, Bibliothecaire auteur) {
        AuditLog log = AuditLog.builder()
                .action(action)
                .entite(entite)
                .entiteId(entiteId)
                .cniEmprunteur(cniEmprunteur)
                .details(details)
                .utilisateur(auteur)
                .build();
        auditLogRepository.save(log);
    }

    // -------------------------------------------------------
    // Consultation des logs
    // -------------------------------------------------------

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getTousLesLogs() {
        return auditLogRepository.findAllByOrderByDateActionDesc()
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getLogsByCni(String cni) {
        return auditLogRepository.findByCniEmprunteurOrderByDateActionDesc(cni)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getLogsByAction(TypeAction action) {
        return auditLogRepository.findByActionOrderByDateActionDesc(action)
                .stream().map(this::toResponse).toList();
    }

    // -------------------------------------------------------
    // Mapping entité → DTO
    // -------------------------------------------------------

    private AuditLogResponse toResponse(AuditLog log) {
        AuditLogResponse r = new AuditLogResponse();
        r.setId(log.getId());
        r.setAction(log.getAction());
        r.setEntite(log.getEntite());
        r.setEntiteId(log.getEntiteId());
        r.setCniEmprunteur(log.getCniEmprunteur());
        r.setDetails(log.getDetails());
        r.setDateAction(log.getDateAction());
        r.setNomBibliothecaire(log.getUtilisateur().getNom());
        return r;
    }
}