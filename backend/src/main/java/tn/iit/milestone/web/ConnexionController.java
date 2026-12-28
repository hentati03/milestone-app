package tn.iit.milestone.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.milestone.security.CompteConnecte;
import tn.iit.milestone.security.RedirectionParRole;

@Controller
public class ConnexionController {

    @GetMapping("/login")
    public String connexion(@AuthenticationPrincipal CompteConnecte compte) {
        return compte == null ? "connexion" : "redirect:" + RedirectionParRole.accueil(compte.getRole());
    }
}
