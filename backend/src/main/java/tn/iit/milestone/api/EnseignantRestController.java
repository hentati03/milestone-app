package tn.iit.milestone.api;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.milestone.dto.ObservationRequete;
import tn.iit.milestone.dto.RenvoiRequete;
import tn.iit.milestone.dto.ReunionRequete;
import tn.iit.milestone.dto.StageDetailDto;
import tn.iit.milestone.dto.StageResumeDto;
import tn.iit.milestone.dto.ValidationRequete;
import tn.iit.milestone.security.CompteConnecte;
import tn.iit.milestone.service.EncadrementService;

@RestController
@RequestMapping("/api/enseignant")
public class EnseignantRestController {

    private final EncadrementService encadrement;

    public EnseignantRestController(EncadrementService encadrement) {
        this.encadrement = encadrement;
    }

    @GetMapping("/stages")
    public List<StageResumeDto> lister(@AuthenticationPrincipal CompteConnecte moi) {
        return encadrement.listerStages(moi.getId());
    }

    @GetMapping("/stages/{id}")
    public StageDetailDto consulter(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id) {
        return encadrement.consulter(moi.getId(), id);
    }

    @PostMapping("/etapes/{id}/validation")
    public StageDetailDto valider(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id,
                                  @Valid @RequestBody ValidationRequete requete) {
        return encadrement.validerEtape(moi.getId(), id, requete.commentaire());
    }

    @PostMapping("/etapes/{id}/renvoi")
    public StageDetailDto renvoyer(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id,
                                   @Valid @RequestBody RenvoiRequete requete) {
        return encadrement.renvoyerEtape(moi.getId(), id, requete.motif());
    }

    @PostMapping("/stages/{id}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public StageDetailDto observer(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id,
                                   @Valid @RequestBody ObservationRequete requete) {
        return encadrement.ajouterObservation(moi.getId(), id, requete);
    }

    @PostMapping("/stages/{id}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public StageDetailDto planifier(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id,
                                    @Valid @RequestBody ReunionRequete requete) {
        return encadrement.planifierReunion(moi.getId(), id, requete);
    }

    @PutMapping("/reunions/{id}")
    public StageDetailDto modifierReunion(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id,
                                          @Valid @RequestBody ReunionRequete requete) {
        return encadrement.modifierReunion(moi.getId(), id, requete);
    }

    @DeleteMapping("/reunions/{id}")
    public StageDetailDto supprimerReunion(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id) {
        return encadrement.supprimerReunion(moi.getId(), id);
    }
}
