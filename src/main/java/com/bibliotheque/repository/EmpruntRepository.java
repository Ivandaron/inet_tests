package com.bibliotheque.repository;

import com.bibliotheque.domain.Emprunt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    /** Emprunts en cours (non retournés) pour un emprunteur. */
    List<Emprunt> findByEmprunteurCniAndDateRetourEffectiveIsNull(String cni);

    /** Tout l'historique d'un emprunteur. */
    List<Emprunt> findByEmprunteurCniOrderByDateEmpruntDesc(String cni);

    /** Emprunts en cours pour un livre (via l'exemplaire). */
    @Query("""
        SELECT e FROM Emprunt e
        JOIN e.exemplaire ex
        WHERE ex.livre.id = :livreId
          AND e.dateRetourEffective IS NULL
        """)
    List<Emprunt> findEmpruntsEnCoursByLivreId(@Param("livreId") Long livreId);

    /** Tous les emprunts en retard (date prévue dépassée, pas encore retournés). */
    @Query("""
        SELECT e FROM Emprunt e
        WHERE e.dateRetourEffective IS NULL
          AND e.dateRetourPrevue < :aujourd_hui
        """)
    List<Emprunt> findEmpruntsEnRetard(@Param("aujourd_hui") LocalDate aujourdhui);

    /** Vérifie si un emprunteur a des retards actifs. */
    @Query("""
        SELECT COUNT(e) > 0 FROM Emprunt e
        WHERE e.emprunteur.cni = :cni
          AND e.dateRetourEffective IS NULL
          AND e.dateRetourPrevue < :aujourd_hui
        """)
    boolean hasRetards(@Param("cni") String cni, @Param("aujourd_hui") LocalDate aujourdhui);

    /** Historique complet des emprunts d'un livre. */
    @Query("""
        SELECT e FROM Emprunt e
        JOIN e.exemplaire ex
        WHERE ex.livre.id = :livreId
        ORDER BY e.dateEmprunt DESC
        """)
    List<Emprunt> findHistoriqueByLivreId(@Param("livreId") Long livreId);
}