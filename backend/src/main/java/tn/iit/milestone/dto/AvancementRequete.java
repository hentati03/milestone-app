package tn.iit.milestone.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvancementRequete(
        @NotNull @Min(0) @Max(100) Integer pourcentage,
        @NotBlank(message = "Décrivez les travaux réalisés.") @Size(max = 2000) String travaux,
        @Size(max = 2000) String difficultes) {
}
