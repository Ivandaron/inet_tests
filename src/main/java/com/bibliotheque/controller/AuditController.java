package com.bibliotheque.controller;


import com.bibliotheque.domain.Enum.TypeAction;
import com.bibliotheque.dto.response.AuditLogResponse;
import com.bibliotheque.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST pour la consultation du journal d'audit (réservé ADMIN).
 *
 * GET /api/audit                → tous les logs
 * GET /api/audit?cni=...        → logs d'un emprunteur
 * GET /api/audit?action=EMPRUNT → logs filtrés par type d'action
 */
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<List<AuditLogResponse>> getLogs(
            @RequestParam(required = false) String cni,
            @RequestParam(required = false) TypeAction action) {

        if (cni != null)    return ResponseEntity.ok(auditService.getLogsByCni(cni));
        if (action != null) return ResponseEntity.ok(auditService.getLogsByAction(action));
        return ResponseEntity.ok(auditService.getTousLesLogs());
    }
}