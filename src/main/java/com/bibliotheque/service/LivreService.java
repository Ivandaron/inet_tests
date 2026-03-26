package com.bibliotheque.service;

import com.bibliotheque.domain.*;


import com.bibliotheque.domain.Enum.EtatExemplaire;
import com.bibliotheque.domain.Enum.TypeAction;
import com.bibliotheque.dto.request.LivreRequest;
import com.bibliotheque.dto.response.ExemplaireResponse;
import com.bibliotheque.dto.response.LivreResponse;
import com.bibliotheque.exception.EmpruntImpossibleException;
import com.bibliotheque.exception.ResourceNotFoundException;
import com.bibliotheque.repository.EmpruntRepository;
import com.bibliotheque.repository.ExemplaireRepository;
import com.bibliotheque.repository.LivreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LivreService {

    private final LivreRepository livreRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final EmpruntRepository empruntRepository;
    private final AuditService auditService;

    // -------------------------------------------------------
    // Lecture
    // -------------------------------------------------------

    @Transactional(readOnly = true)
    public List<LivreResponse> getTousLesLivres() {
        return livreRepository.findByEstSupprimefalse()
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LivreResponse getLivreById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<LivreResponse> rechercherParTitre(String titre) {
        return livreRepository.findByTitreContainingIgnoreCaseAndEstSupprimeFalse(titre)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LivreResponse> rechercherParAuteur(String auteur) {
        return livreRepository.findByAuteurContainingIgnoreCaseAndEstSupprimeFalse(auteur)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LivreResponse> getLivresDisponibles() {
        return livreRepository.findLivresDisponibles()
                .stream().map(this::toResponse).toList();
    }

    // -------------------------------------------------------
    // Création
    // -------------------------------------------------------

    @Transactional
    public LivreResponse creerLivre(LivreRequest request, Bibliothecaire auteur) {
        Livre livre = Livre.builder()
                .titre(request.getTitre())
                .auteur(request.getAuteur())
                .datePublication(request.getDatePublication())
                .resume(request.getResume())
                .totalExemplaires(request.getTotalExemplaires())
                .seuilMinimal(request.getSeuilMinimal())
                .build();
        livre = livreRepository.save(livre);

        // Génération automatique des exemplaires
        String prefix = genererPrefixe(request.getTitre());
        for (int i = 1; i <= request.getTotalExemplaires(); i++) {
            Exemplaire ex = Exemplaire.builder()
                    .numeroInventaire(String.format("%s-%03d", prefix, i))
                    .etat(EtatExemplaire.BON)
                    .livre(livre)
                    .build();
            exemplaireRepository.save(ex);
        }

        auditService.log(TypeAction.AJOUT_LIVRE, "livre", livre.getId(), null,
                String.format("Ajout du livre \"%s\" (%d exemplaires, seuil %d)",
                        livre.getTitre(), livre.getTotalExemplaires(), livre.getSeuilMinimal()),
                auteur);

        return toResponse(livreRepository.findById(livre.getId()).orElseThrow());
    }

    // -------------------------------------------------------
    // Modification
    // -------------------------------------------------------

    @Transactional
    public LivreResponse modifierLivre(Long id, LivreRequest request, Bibliothecaire auteur) {
        Livre livre = findOrThrow(id);
        String ancienTitre = livre.getTitre();

        livre.setTitre(request.getTitre());
        livre.setAuteur(request.getAuteur());
        livre.setDatePublication(request.getDatePublication());
        livre.setResume(request.getResume());
        livre.setSeuilMinimal(request.getSeuilMinimal());

        livreRepository.save(livre);

        auditService.log(TypeAction.MODIFICATION_LIVRE, "livre", livre.getId(), null,
                String.format("Modification : titre \"%s\" → \"%s\"", ancienTitre, livre.getTitre()),
                auteur);

        return toResponse(livre);
    }

    // -------------------------------------------------------
    // Suppression logique
    // -------------------------------------------------------

    @Transactional
    public void supprimerLivre(Long id, Bibliothecaire auteur) {
        Livre livre = findOrThrow(id);

        // Règle métier : impossible si des exemplaires sont empruntés
        boolean aDesEmpruntsActifs = !empruntRepository
                .findEmpruntsEnCoursByLivreId(id).isEmpty();
        if (aDesEmpruntsActifs) {
            throw new EmpruntImpossibleException(
                    "Impossible de supprimer : des exemplaires de \"" + livre.getTitre()
                            + "\" sont encore empruntés.");
        }

        livre.setEstSupprime(true);
        livreRepository.save(livre);

        auditService.log(TypeAction.SUPPRESSION_LIVRE, "livre", livre.getId(), null,
                "Suppression du livre \"" + livre.getTitre() + "\"", auteur);
    }

    // -------------------------------------------------------
    // Helpers privés
    // -------------------------------------------------------

    private Livre findOrThrow(Long id) {
        return livreRepository.findById(id)
                .filter(l -> !l.isEstSupprime())
                .orElseThrow(() -> new ResourceNotFoundException("Livre introuvable avec l'id : " + id));
    }

    private String genererPrefixe(String titre) {
        return titre.replaceAll("[^a-zA-ZÀ-ÿ]", "")
                .substring(0, Math.min(3, titre.replaceAll("[^a-zA-ZÀ-ÿ]", "").length()))
                .toUpperCase();
    }

    // -------------------------------------------------------
    // Mapping entité → DTO
    // -------------------------------------------------------

    public LivreResponse toResponse(Livre livre) {
        LivreResponse r = new LivreResponse();
        r.setId(livre.getId());
        r.setTitre(livre.getTitre());
        r.setAuteur(livre.getAuteur());
        r.setDatePublication(livre.getDatePublication());
        r.setResume(livre.getResume());
        r.setTotalExemplaires(livre.getTotalExemplaires());
        r.setSeuilMinimal(livre.getSeuilMinimal());
        r.setNombreDisponibles(livre.getNombreDisponibles());
        r.setPeutEtreEmprunte(livre.isPeutEtreEmprunte());
        r.setExemplaires(
                livre.getExemplaires().stream().map(e -> {
                    ExemplaireResponse er = new ExemplaireResponse();
                    er.setId(e.getId());
                    er.setNumeroInventaire(e.getNumeroInventaire());
                    er.setEtat(e.getEtat());
                    er.setEstEmprunte(e.isEstEmprunte());
                    return er;
                }).toList()
        );
        return r;
    }
}