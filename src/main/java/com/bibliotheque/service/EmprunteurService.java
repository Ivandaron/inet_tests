package com.bibliotheque.service;


import com.bibliotheque.domain.Bibliothecaire;
import com.bibliotheque.domain.Emprunteur;
import com.bibliotheque.domain.Enum.TypeAction;
import com.bibliotheque.dto.request.EmprunteurRequest;
import com.bibliotheque.dto.response.EmprunteurResponse;
import com.bibliotheque.exception.ConflictException;
import com.bibliotheque.exception.ResourceNotFoundException;
import com.bibliotheque.exception.SuspensionImpossibleException;
import com.bibliotheque.repository.EmpruntRepository;
import com.bibliotheque.repository.EmprunteurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmprunteurService {

    private final EmprunteurRepository emprunteurRepository;
    private final EmpruntRepository empruntRepository;
    private final AuditService auditService;

    // -------------------------------------------------------
    // Lecture
    // -------------------------------------------------------

    @Transactional(readOnly = true)
    public List<EmprunteurResponse> getTousLesEmprunteurs() {
        return emprunteurRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmprunteurResponse getEmprunteurByCni(String cni) {
        return toResponse(findOrThrow(cni));
    }

    @Transactional(readOnly = true)
    public List<EmprunteurResponse> rechercherParNom(String nom) {
        return emprunteurRepository.findByNomContainingIgnoreCase(nom)
                .stream().map(this::toResponse).toList();
    }

    // -------------------------------------------------------
    // Inscription
    // -------------------------------------------------------

    @Transactional
    public EmprunteurResponse inscrire(EmprunteurRequest request, Bibliothecaire auteur) {
        // Règle métier : CNI unique
        if (emprunteurRepository.existsByCni(request.getCni())) {
            throw new ConflictException("Un emprunteur avec la CNI " + request.getCni() + " existe déjà.");
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()
                && emprunteurRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Cet email est déjà utilisé par un autre emprunteur.");
        }

        Emprunteur emprunteur = Emprunteur.builder()
                .cni(request.getCni())
                .nom(request.getNom())
                .email(request.getEmail())
                .telephone(request.getTelephone())
                .dateInscription(LocalDate.now())
                .build();
        emprunteurRepository.save(emprunteur);

        auditService.log(TypeAction.INSCRIPTION_EMPRUNTEUR, "emprunteur", null,
                emprunteur.getCni(),
                "Inscription de " + emprunteur.getNom() + " (CNI : " + emprunteur.getCni() + ")",
                auteur);

        return toResponse(emprunteur);
    }

    // -------------------------------------------------------
    // Suspension
    // -------------------------------------------------------

    @Transactional
    public EmprunteurResponse suspendre(String cni, Bibliothecaire auteur) {
        Emprunteur emprunteur = findOrThrow(cni);

        // Règle métier : suspension impossible si emprunts en cours
        boolean aDesEmpruntsEnCours = !empruntRepository
                .findByEmprunteurCniAndDateRetourEffectiveIsNull(cni).isEmpty();
        if (aDesEmpruntsEnCours) {
            throw new SuspensionImpossibleException(
                    "Impossible de suspendre " + emprunteur.getNom()
                            + " : il/elle a encore des emprunts en cours.");
        }

        emprunteur.setActif(false);
        emprunteurRepository.save(emprunteur);

        auditService.log(TypeAction.SUSPENSION_EMPRUNTEUR, "emprunteur", null,
                cni, "Suspension de " + emprunteur.getNom(), auteur);

        return toResponse(emprunteur);
    }

    // -------------------------------------------------------
    // Réactivation
    // -------------------------------------------------------

    @Transactional
    public EmprunteurResponse reactiver(String cni, Bibliothecaire auteur) {
        Emprunteur emprunteur = findOrThrow(cni);
        emprunteur.setActif(true);
        emprunteurRepository.save(emprunteur);

        auditService.log(TypeAction.REACTIVATION_EMPRUNTEUR, "emprunteur", null,
                cni, "Réactivation de " + emprunteur.getNom(), auteur);

        return toResponse(emprunteur);
    }

    // -------------------------------------------------------
    // Helpers
    // -------------------------------------------------------

    public Emprunteur findOrThrow(String cni) {
        return emprunteurRepository.findByCni(cni)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Emprunteur introuvable avec la CNI : " + cni));
    }

    public EmprunteurResponse toResponse(Emprunteur e) {
        EmprunteurResponse r = new EmprunteurResponse();
        r.setCni(e.getCni());
        r.setNom(e.getNom());
        r.setEmail(e.getEmail());
        r.setTelephone(e.getTelephone());
        r.setActif(e.isActif());
        r.setDateInscription(e.getDateInscription());
        r.setNombreEmpruntsEnCours(e.getEmpruntsEnCours().size());
        r.setADesRetards(e.aDesRetards());
        return r;
    }
}