package com.bibliotheque.controller;

import com.bibliotheque.domain.Bibliothecaire;
import com.bibliotheque.dto.request.EmprunteurRequest;
import com.bibliotheque.dto.response.EmprunteurResponse;
import com.bibliotheque.service.BibliothecaireService;
import com.bibliotheque.service.EmprunteurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST pour la gestion des emprunteurs (identifiés par CNI).
 *
 * GET    /api/emprunteurs             → tous les emprunteurs
 * GET    /api/emprunteurs/{cni}       → un emprunteur
 * GET    /api/emprunteurs?nom=...     → recherche par nom
 * POST   /api/emprunteurs             → inscrire un emprunteur
 * PATCH  /api/emprunteurs/{cni}/suspendre  → suspendre
 * PATCH  /api/emprunteurs/{cni}/reactiver  → réactiver
 */
@RestController
@RequestMapping("/api/emprunteurs")
@RequiredArgsConstructor
public class EmprunteurController {

    private final EmprunteurService emprunteurService;
    private final BibliothecaireService bibliothecaireService;

    @GetMapping
    public ResponseEntity<List<EmprunteurResponse>> getEmprunteurs(
            @RequestParam(required = false) String nom) {
        if (nom != null) return ResponseEntity.ok(emprunteurService.rechercherParNom(nom));
        return ResponseEntity.ok(emprunteurService.getTousLesEmprunteurs());
    }

    @GetMapping("/{cni}")
    public ResponseEntity<EmprunteurResponse> getEmprunteur(@PathVariable String cni) {
        return ResponseEntity.ok(emprunteurService.getEmprunteurByCni(cni));
    }

    @PostMapping
    public ResponseEntity<EmprunteurResponse> inscrire(@Valid @RequestBody EmprunteurRequest request) {
        Bibliothecaire auteur = bibliothecaireService.getBibliothecaireConnecte();
        EmprunteurResponse response = emprunteurService.inscrire(request, auteur);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{cni}/suspendre")
    public ResponseEntity<EmprunteurResponse> suspendre(@PathVariable String cni) {
        Bibliothecaire auteur = bibliothecaireService.getBibliothecaireConnecte();
        return ResponseEntity.ok(emprunteurService.suspendre(cni, auteur));
    }

    @PatchMapping("/{cni}/reactiver")
    public ResponseEntity<EmprunteurResponse> reactiver(@PathVariable String cni) {
        Bibliothecaire auteur = bibliothecaireService.getBibliothecaireConnecte();
        return ResponseEntity.ok(emprunteurService.reactiver(cni, auteur));
    }
}