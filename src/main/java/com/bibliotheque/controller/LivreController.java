package com.bibliotheque.controller;

import com.bibliotheque.domain.Bibliothecaire;
import com.bibliotheque.dto.request.LivreRequest;
import com.bibliotheque.dto.response.EmpruntResponse;
import com.bibliotheque.dto.response.LivreResponse;
import com.bibliotheque.service.BibliothecaireService;
import com.bibliotheque.service.EmpruntService;
import com.bibliotheque.service.LivreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST pour la gestion des livres.
 *
 * GET    /api/livres                  → tous les livres
 * GET    /api/livres/{id}             → un livre
 * GET    /api/livres/disponibles      → livres empruntables
 * GET    /api/livres?titre=...        → recherche par titre
 * GET    /api/livres?auteur=...       → recherche par auteur
 * GET    /api/livres/{id}/historique  → historique des emprunts
 * POST   /api/livres                  → créer un livre
 * PUT    /api/livres/{id}             → modifier un livre
 * DELETE /api/livres/{id}             → supprimer (logique)
 */
@RestController
@RequestMapping("/api/livres")
@RequiredArgsConstructor
public class LivreController {

    private final LivreService livreService;
    private final EmpruntService empruntService;
    private final BibliothecaireService bibliothecaireService;

    @GetMapping
    public ResponseEntity<List<LivreResponse>> getLivres(
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String auteur) {

        if (titre != null) return ResponseEntity.ok(livreService.rechercherParTitre(titre));
        if (auteur != null) return ResponseEntity.ok(livreService.rechercherParAuteur(auteur));
        return ResponseEntity.ok(livreService.getTousLesLivres());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LivreResponse> getLivre(@PathVariable Long id) {
        return ResponseEntity.ok(livreService.getLivreById(id));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<LivreResponse>> getLivresDisponibles() {
        return ResponseEntity.ok(livreService.getLivresDisponibles());
    }

    @GetMapping("/{id}/historique")
    public ResponseEntity<List<EmpruntResponse>> getHistorique(@PathVariable Long id) {
        return ResponseEntity.ok(empruntService.getHistoriqueLivre(id));
    }

    @PostMapping
    public ResponseEntity<LivreResponse> creerLivre(@Valid @RequestBody LivreRequest request) {
        Bibliothecaire auteur = bibliothecaireService.getBibliothecaireConnecte();
        LivreResponse created = livreService.creerLivre(request, auteur);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LivreResponse> modifierLivre(
            @PathVariable Long id,
            @Valid @RequestBody LivreRequest request) {
        Bibliothecaire auteur = bibliothecaireService.getBibliothecaireConnecte();
        return ResponseEntity.ok(livreService.modifierLivre(id, request, auteur));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerLivre(@PathVariable Long id) {
        Bibliothecaire auteur = bibliothecaireService.getBibliothecaireConnecte();
        livreService.supprimerLivre(id, auteur);
        return ResponseEntity.noContent().build();
    }
}