package tn.iit.milestone.api;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.milestone.dto.AvancementRequete;
import tn.iit.milestone.dto.LivrableRequete;
import tn.iit.milestone.dto.SoumissionRequete;
import tn.iit.milestone.dto.StageDetailDto;
import tn.iit.milestone.dto.StageResumeDto;
import tn.iit.milestone.security.CompteConnecte;
import tn.iit.milestone.service.EspaceEtudiantService;

@RestController
@RequestMapping("/api/etudiant")
public class EtudiantRestController {

    private final EspaceEtudiantService espace;

    public EtudiantRestController(EspaceEtudiantService espace) {
        this.espace = espace;
    }

    @GetMapping("/stages")
    public List<StageResumeDto> lister(@AuthenticationPrincipal CompteConnecte moi) {
        return espace.listerStages(moi.getId());
    }

    @GetMapping("/stages/{id}")
    public StageDetailDto consulter(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id) {
        return espace.consulter(moi.getId(), id);
    }

    @PostMapping("/stages/{id}/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    public StageDetailDto declarer(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id,
                                   @Valid @RequestBody AvancementRequete requete) {
        return espace.declarerAvancement(moi.getId(), id, requete);
    }

    @PostMapping("/stages/{id}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public StageDetailDto deposer(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id,
                                  @Valid @RequestBody LivrableRequete requete) {
        return espace.deposerLivrable(moi.getId(), id, requete);
    }

    @DeleteMapping("/livrables/{id}")
    public StageDetailDto retirer(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id) {
        return espace.retirerLivrable(moi.getId(), id);
    }

    @PostMapping("/etapes/{id}/soumission")
    public StageDetailDto soumettre(@AuthenticationPrincipal CompteConnecte moi, @PathVariable Long id,
                                    @Valid @RequestBody SoumissionRequete requete) {
        return espace.soumettreEtape(moi.getId(), id, requete.message());
    }
}
