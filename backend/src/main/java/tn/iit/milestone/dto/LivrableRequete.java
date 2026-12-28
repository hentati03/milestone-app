package tn.iit.milestone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Le lien est limité à http(s) : une URL « javascript: » s'exécuterait chez l'encadrant. */
public record LivrableRequete(
        @NotBlank(message = "Donnez un titre au livrable.") @Size(max = 160) String titre,
        @Size(max = 500)
        @Pattern(regexp = "^$|^https?://\\S+$", message = "Le lien doit commencer par http:// ou https://.") String url,
        @Size(max = 1000) String description) {
}
