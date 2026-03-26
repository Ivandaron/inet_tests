package com.bibliotheque.controller;

import com.bibliotheque.domain.Bibliothecaire;
import com.bibliotheque.dto.request.LoginRequest;
import com.bibliotheque.dto.response.JwtResponse;
import com.bibliotheque.repository.BibliothecaireRepository;
import com.bibliotheque.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * POST /api/auth/login → retourne un token JWT
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final BibliothecaireRepository bibliothecaireRepository;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getLogin(), request.getMotDePasse())
        );

        String token = jwtUtil.generateToken(auth.getName());

        Bibliothecaire b = bibliothecaireRepository.findByLogin(auth.getName()).orElseThrow();

        return ResponseEntity.ok(new JwtResponse(
                token, b.getId(), b.getNom(), b.getLogin(), b.getRole().name()
        ));
    }
}