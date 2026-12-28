package tn.iit.milestone.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Étapes ajoutées à chaque nouveau stage. Modifiables dans application.yml sans toucher au code. */
@Validated
@ConfigurationProperties("milestone.plan-suivi")
public record PlanSuiviProperties(@NotEmpty List<@Valid EtapeModele> etapes) {

    public record EtapeModele(@NotBlank String libelle, String description) {
    }
}
