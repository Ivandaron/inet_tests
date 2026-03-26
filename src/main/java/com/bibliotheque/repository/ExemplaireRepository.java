package com.bibliotheque.repository;

import com.bibliotheque.domain.Exemplaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExemplaireRepository extends JpaRepository<Exemplaire, Long> {

    List<Exemplaire> findByLivreId(Long livreId);

    /** Premier exemplaire disponible (non emprunté) pour un livre donné. */
    Optional<Exemplaire> findFirstByLivreIdAndEstEmprunteFalse(Long livreId);

    List<Exemplaire> findByLivreIdAndEstEmprunteFalse(Long livreId);

    long countByLivreIdAndEstEmprunteFalse(Long livreId);
}