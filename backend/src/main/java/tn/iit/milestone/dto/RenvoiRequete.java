package tn.iit.milestone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenvoiRequete(
        @NotBlank(message = "Expliquez ce qui doit être repris.") @Size(max = 1000) String motif) {
}
