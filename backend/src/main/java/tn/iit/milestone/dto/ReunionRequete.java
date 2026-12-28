package tn.iit.milestone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import tn.iit.milestone.domain.StatutReunion;

/** @param statut ignoré à la création : une nouvelle réunion est toujours planifiée */
public record ReunionRequete(
        @NotNull(message = "Choisissez une date et une heure.") LocalDateTime dateHeure,
        @NotBlank(message = "Indiquez une salle ou un lien.") @Size(max = 200) String lieu,
        @NotBlank(message = "Indiquez l'ordre du jour.") @Size(max = 1000) String ordreDuJour,
        StatutReunion statut,
        @Size(max = 4000) String compteRendu) {
}
