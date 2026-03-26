package com.bibliotheque.repository;

import com.bibliotheque.domain.Emprunteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmprunteurRepository extends JpaRepository<Emprunteur, String> {

    Optional<Emprunteur> findByCni(String cni);

    boolean existsByCni(String cni);

    boolean existsByEmail(String email);

    List<Emprunteur> findByActifTrue();

    List<Emprunteur> findByNomContainingIgnoreCase(String nom);
}