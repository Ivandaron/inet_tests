package com.bibliotheque.domain.Enum;

public enum TypeAction {
    // Livres
    AJOUT_LIVRE,
    MODIFICATION_LIVRE,
    SUPPRESSION_LIVRE,

    // Emprunts
    EMPRUNT,
    RETOUR,

    // Emprunteurs
    INSCRIPTION_EMPRUNTEUR,
    SUSPENSION_EMPRUNTEUR,
    REACTIVATION_EMPRUNTEUR,

    // Système
    CONNEXION
}
