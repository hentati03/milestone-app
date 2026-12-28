package tn.iit.milestone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.milestone.domain.TypeObservation;

public record ObservationRequete(
        @NotNull TypeObservation type,
        @NotBlank(message = "Écrivez le contenu de l'observation.") @Size(max = 2000) String contenu) {
}
