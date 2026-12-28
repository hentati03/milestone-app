package tn.iit.milestone.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.milestone.service.StatistiquesService;

@Controller
public class TableauDeBordController {

    private final StatistiquesService statistiques;

    public TableauDeBordController(StatistiquesService statistiques) {
        this.statistiques = statistiques;
    }

    @GetMapping("/admin")
    public String afficher(Model model) {
        model.addAttribute("stats", statistiques.calculer());
        return "admin/tableau-de-bord";
    }
}
