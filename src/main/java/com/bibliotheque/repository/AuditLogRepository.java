package com.bibliotheque.repository;

import com.bibliotheque.domain.AuditLog;
import com.bibliotheque.domain.Enum.TypeAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /** Tous les logs triés du plus récent au plus ancien. */
    List<AuditLog> findAllByOrderByDateActionDesc();

    /** Logs filtrés par CNI d'emprunteur. */
    List<AuditLog> findByCniEmprunteurOrderByDateActionDesc(String cni);

    /** Logs filtrés par type d'action. */
    List<AuditLog> findByActionOrderByDateActionDesc(TypeAction action);

    /** Logs liés à un bibliothécaire spécifique. */
    List<AuditLog> findByUtilisateurIdOrderByDateActionDesc(Long utilisateurId);
}