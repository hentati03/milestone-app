package tn.iit.milestone.dto;

import java.time.LocalDateTime;
import tn.iit.milestone.domain.StatutEtape;

/** @param courante vrai pour la première étape non validée d'un stage en cours */
public record EtapeDto(
        Long id,
        int ordre,
        String libelle,
        String description,
        StatutEtape statut,
        boolean courante,
        String messageEtudiant,
        String commentaireEncadrant,
        LocalDateTime soumiseLe,
        LocalDateTime traiteeLe) {
}
