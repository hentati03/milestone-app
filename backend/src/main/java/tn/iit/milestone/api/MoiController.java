package tn.iit.milestone.api;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.milestone.dto.UtilisateurConnecteDto;
import tn.iit.milestone.security.CompteConnecte;

@RestController
public class MoiController {

    @GetMapping("/api/moi")
    public UtilisateurConnecteDto moi(@AuthenticationPrincipal CompteConnecte compte) {
        return new UtilisateurConnecteDto(compte.getId(), compte.getNomComplet(), compte.getUsername(),
                compte.getRole());
    }
}
