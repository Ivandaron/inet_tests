package com.bibliotheque.repository;

import com.bibliotheque.domain.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivreRepository extends JpaRepository<Livre, Long> {

    List<Livre> findByEstSupprimefalse();

    List<Livre> findByTitreContainingIgnoreCaseAndEstSupprimeFalse(String titre);

    List<Livre> findByAuteurContainingIgnoreCaseAndEstSupprimeFalse(String auteur);

    /** Livres ayant au moins un exemplaire disponible, en tenant compte du seuil. */
    @Query("""
        SELECT DISTINCT l FROM Livre l
        JOIN l.exemplaires e
        WHERE l.estSupprime = false
          AND e.estEmprunte = false
        GROUP BY l
        HAVING COUNT(e) > l.seuilMinimal
        """)
    List<Livre> findLivresDisponibles();
}