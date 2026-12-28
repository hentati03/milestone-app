package tn.iit.milestone.dto;

import java.time.LocalDate;
import java.util.List;
import tn.iit.milestone.domain.StatutStage;

/** @param encadrant nom de l'encadrant, ou null si aucun n'est affecté */
public record StageResumeDto(
        Long id,
        String sujet,
        StatutStage statut,
        LocalDate dateDebut,
        LocalDate dateFin,
        int progression,
        String etudiant,
        String filiere,
        String entreprise,
        String encadrant,
        List<EtapeDto> etapes) {
}
