package com.bibliotheque.security;

import com.bibliotheque.domain.Bibliothecaire;
import com.bibliotheque.repository.BibliothecaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implémentation de UserDetailsService pour Spring Security.
 * Charge un Bibliothecaire depuis la DB via son login.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final BibliothecaireRepository bibliothecaireRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Bibliothecaire bibliothecaire = bibliothecaireRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Bibliothécaire introuvable avec le login : " + login));

        return User.builder()
                .username(bibliothecaire.getLogin())
                .password(bibliothecaire.getMotDePasse())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + bibliothecaire.getRole().name())))
                .accountLocked(!bibliothecaire.isActif())
                .build();
    }
}