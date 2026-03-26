package com.bibliotheque.service;

import com.bibliotheque.domain.Bibliothecaire;
import com.bibliotheque.dto.request.BibliothecaireRequest;
import com.bibliotheque.dto.response.BibliothecaireResponse;
import com.bibliotheque.exception.ConflictException;
import com.bibliotheque.exception.ResourceNotFoundException;
import com.bibliotheque.repository.BibliothecaireRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service utilitaire : récupère le bibliothécaire connecté depuis le SecurityContext.
 * Utilisé par tous les controllers pour passer l'auteur aux services métier.
 */
@Service
@RequiredArgsConstructor
@Builder
public class BibliothecaireService {

    private final BibliothecaireRepository bibliothecaireRepository;
    private final PasswordEncoder passwordEncoder;
    //private final BibliothecaireResponse bibliothecaireResponse;

    /**
     * Retourne le Bibliothecaire correspondant au token JWT de la requête en cours.
     */
    @Transactional(readOnly = true)
    public Bibliothecaire getBibliothecaireConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String login = auth.getName();
        return bibliothecaireRepository.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Bibliothécaire connecté introuvable : " + login));
    }

    // Dans BibliothecaireService.java, ajouter ces méthodes :

    @Transactional
    public BibliothecaireResponse  creer(BibliothecaireRequest request) {
        // Règle : login unique
        if (bibliothecaireRepository.existsByLogin(request.getLogin())) {
            throw new ConflictException(
                    "Le login '" + request.getLogin() + "' est déjà pris.");
        }

        Bibliothecaire b = Bibliothecaire.builder()
                .nom(request.getNom())
                .login(request.getLogin())
                // ← BCrypt hash ici, jamais stocker en clair
                .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
                .role(request.getRole())
                .build();

        bibliothecaireRepository.save(b);
        return toResponse(b);
    }

    @Transactional(readOnly = true)
    public List<BibliothecaireResponse> getTous() {
        return bibliothecaireRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public BibliothecaireResponse desactiver(Long id) {
        Bibliothecaire b = bibliothecaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Bibliothécaire introuvable : " + id));
        b.setActif(false);
        bibliothecaireRepository.save(b);
        return toResponse(b);
    }

    // Mapping privé
    private BibliothecaireResponse toResponse(Bibliothecaire b) {
        BibliothecaireResponse r = new BibliothecaireResponse();
        r.setId(b.getId());
        r.setNom(b.getNom());
        r.setLogin(b.getLogin());
        r.setRole(b.getRole());
        r.setActif(b.isActif());
        return r;
    }
}
