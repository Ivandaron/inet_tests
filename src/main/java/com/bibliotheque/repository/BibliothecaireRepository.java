package com.bibliotheque.repository;

import com.bibliotheque.domain.Bibliothecaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BibliothecaireRepository extends JpaRepository<Bibliothecaire, Long> {

    Optional<Bibliothecaire> findByLogin(String login);

    boolean existsByLogin(String login);
}