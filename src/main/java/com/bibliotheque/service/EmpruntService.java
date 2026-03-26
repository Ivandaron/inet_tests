package com.bibliotheque.service;

import com.bibliotheque.domain.*;

import com.bibliotheque.domain.Enum.TypeAction;
import com.bibliotheque.dto.request.EmpruntRequest;
import com.bibliotheque.dto.response.EmpruntResponse;
import com.bibliotheque.exception.EmpruntImpossibleException;
import com.bibliotheque.exception.ResourceNotFoundException;
import com.bibliotheque.repository.EmpruntRepository;
import com.bibliotheque.repository.ExemplaireRepository;
import com.bibliotheque.repository.LivreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmpruntService {

    /** Durée standard d'un emprunt en jours (reproduit la règle du demo.html). */
    private static final int DUREE_EMPRUNT_JOURS = 15;

    private final EmpruntRepository empruntRepository;
    private final LivreRepository livreRepository;
    private final ExemplaireRepository exemplaireRepository;
    private final EmprunteurService emprunteurService;
    private final AuditService auditService;

    // -------------------------------------------------------
    // Emprunt d'un livre
    // -------------------------------------------------------

    @Transactional
    public EmpruntResponse emprunterLivre(EmpruntRequest request, Bibliothecaire bibliothecaire) {
        Emprunteur emprunteur = emprunteurService.findOrThrow(request.getCni());

        // ── Règle 1 : emprunteur actif ──────────────────────────────
        if (!emprunteur.isActif()) {
            throw new EmpruntImpossibleException(
                    "L'emprunteur " + emprunteur.getNom() + " est suspendu et ne peut pas emprunter.");
        }

        // ── Règle 2 : aucun retard en cours ─────────────────────────
        boolean aDesRetards = empruntRepository.hasRetards(request.getCni(), LocalDate.now());
        if (aDesRetards) {
            throw new EmpruntImpossibleException(
                    "Emprunt impossible : " + emprunteur.getNom()
                            + " a des retours en retard. Veuillez d'abord rapporter les livres en retard.");
        }

        // ── Règle 3 : livre existant et disponible au-dessus du seuil ─
        Livre livre = livreRepository.findById(request.getLivreId())
                .filter(l -> !l.isEstSupprime())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Livre introuvable avec l'id : " + request.getLivreId()));

        if (!livre.isPeutEtreEmprunte()) {
            long disponibles = livre.getNombreDisponibles();
            throw new EmpruntImpossibleException(
                    String.format("Emprunt impossible : \"%s\" n'a que %d exemplaire(s) disponible(s) " +
                                    "et le seuil minimal est de %d.",
                            livre.getTitre(), disponibles, livre.getSeuilMinimal()));
        }

        // ── Trouver un exemplaire libre ──────────────────────────────
        Exemplaire exemplaire = exemplaireRepository
                .findFirstByLivreIdAndEstEmprunteFalse(livre.getId())
                .orElseThrow(() -> new EmpruntImpossibleException(
                        "Aucun exemplaire disponible pour \"" + livre.getTitre() + "\"."));

        // ── Créer l'emprunt ──────────────────────────────────────────
        exemplaire.setEstEmprunte(true);
        exemplaireRepository.save(exemplaire);

        Emprunt emprunt = Emprunt.builder()
                .exemplaire(exemplaire)
                .emprunteur(emprunteur)
                .creePar(bibliothecaire)
                .dateEmprunt(LocalDateTime.now())
                .dateRetourPrevue(LocalDate.now().plusDays(DUREE_EMPRUNT_JOURS))
                .build();
        empruntRepository.save(emprunt);

        auditService.log(TypeAction.EMPRUNT, "emprunt", emprunt.getId(),
                emprunteur.getCni(),
                String.format("Emprunt de \"%s\" (exemplaire %s) par %s",
                        livre.getTitre(), exemplaire.getNumeroInventaire(), emprunteur.getNom()),
                bibliothecaire);

        return toResponse(emprunt);
    }

    // -------------------------------------------------------
    // Retour d'un livre
    // -------------------------------------------------------

    @Transactional
    public EmpruntResponse retournerLivre(Long empruntId, Bibliothecaire bibliothecaire) {
        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Emprunt introuvable avec l'id : " + empruntId));

        if (!emprunt.isEnCours()) {
            throw new EmpruntImpossibleException(
                    "Cet emprunt a déjà été clôturé le " + emprunt.getDateRetourEffective() + ".");
        }

        // Marquer le retour
        emprunt.setDateRetourEffective(LocalDateTime.now());
        empruntRepository.save(emprunt);

        // Libérer l'exemplaire
        Exemplaire exemplaire = emprunt.getExemplaire();
        exemplaire.setEstEmprunte(false);
        exemplaireRepository.save(exemplaire);

        Livre livre = exemplaire.getLivre();
        auditService.log(TypeAction.RETOUR, "emprunt", emprunt.getId(),
                emprunt.getEmprunteur().getCni(),
                String.format("Retour de \"%s\" (exemplaire %s) par %s",
                        livre.getTitre(), exemplaire.getNumeroInventaire(),
                        emprunt.getEmprunteur().getNom()),
                bibliothecaire);

        return toResponse(emprunt);
    }

    // -------------------------------------------------------
    // Consultation
    // -------------------------------------------------------

    @Transactional(readOnly = true)
    public List<EmpruntResponse> getEmpruntsEnCours(String cni) {
        return empruntRepository.findByEmprunteurCniAndDateRetourEffectiveIsNull(cni)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EmpruntResponse> getHistoriqueEmprunteur(String cni) {
        return empruntRepository.findByEmprunteurCniOrderByDateEmpruntDesc(cni)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EmpruntResponse> getHistoriqueLivre(Long livreId) {
        return empruntRepository.findHistoriqueByLivreId(livreId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EmpruntResponse> getTousLesEmpruntsEnRetard() {
        return empruntRepository.findEmpruntsEnRetard(LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    // -------------------------------------------------------
    // Mapping entité → DTO
    // -------------------------------------------------------

    private EmpruntResponse toResponse(Emprunt e) {
        EmpruntResponse r = new EmpruntResponse();
        r.setId(e.getId());
        r.setNumeroInventaire(e.getExemplaire().getNumeroInventaire());
        r.setTitreLivre(e.getExemplaire().getLivre().getTitre());
        r.setNomEmprunteur(e.getEmprunteur().getNom());
        r.setCniEmprunteur(e.getEmprunteur().getCni());
        r.setNomBibliothecaire(e.getCreePar().getNom());
        r.setDateEmprunt(e.getDateEmprunt());
        r.setDateRetourPrevue(e.getDateRetourPrevue());
        r.setDateRetourEffective(e.getDateRetourEffective());
        r.setEnCours(e.isEnCours());
        r.setEnRetard(e.isEnRetard());
        return r;
    }
}