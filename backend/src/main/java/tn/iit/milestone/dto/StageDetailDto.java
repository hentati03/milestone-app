package tn.iit.milestone.dto;

import java.time.LocalDate;
import java.util.List;
import tn.iit.milestone.domain.StatutStage;

/** @param encadrant null si aucun enseignant n'est affecté */
public record StageDetailDto(
        Long id,
        String sujet,
        String description,
        StatutStage statut,
        LocalDate dateDebut,
        LocalDate dateFin,
        int progression,
        ContactDto etudiant,
        ContactDto entreprise,
        ContactDto encadrant,
        List<EtapeDto> etapes,
        List<ReunionDto> reunions,
        List<ObservationDto> observations,
        List<AvancementDto> avancements,
        List<LivrableDto> livrables) {
}
