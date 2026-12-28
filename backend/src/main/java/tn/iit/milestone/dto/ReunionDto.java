package tn.iit.milestone.dto;

import java.time.LocalDateTime;
import tn.iit.milestone.domain.StatutReunion;

public record ReunionDto(Long id, LocalDateTime dateHeure, String lieu, String ordreDuJour,
                         String compteRendu, StatutReunion statut) {
}
