package com.bibliotheque.controller;

import com.bibliotheque.dto.request.BibliothecaireRequest;
import com.bibliotheque.dto.response.BibliothecaireResponse;
import com.bibliotheque.service.BibliothecaireService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Routes réservées à l'administrateur.
 * Toute la classe est protégée par @PreAuthorize — un BIBLIOTHECAIRE
 * qui essaie d'appeler ces routes reçoit un 403 Forbidden.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")   // ← toute la classe est protégée
public class AdminController {

    private final BibliothecaireService bibliothecaireService;

    // Lister tous les bibliothécaires
    @GetMapping("/bibliothecaires")
    public ResponseEntity<List<BibliothecaireResponse>> lister() {
        return ResponseEntity.ok(bibliothecaireService.getTous());
    }

    // Créer un nouveau bibliothécaire
    @PostMapping("/bibliothecaires")
    public ResponseEntity<BibliothecaireResponse> creer(
            @Valid @RequestBody BibliothecaireRequest request) {
        BibliothecaireResponse created = bibliothecaireService.creer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Désactiver un bibliothécaire (sans le supprimer)
    @PatchMapping("/bibliothecaires/{id}/desactiver")
    public ResponseEntity<BibliothecaireResponse> desactiver(@PathVariable Long id) {
        return ResponseEntity.ok(bibliothecaireService.desactiver(id));
    }
}