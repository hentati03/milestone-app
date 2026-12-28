package tn.iit.milestone.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.milestone.dto.EntrepriseForm;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.service.EntrepriseService;

@Controller
@RequestMapping("/admin/entreprises")
public class EntrepriseController {

    private static final String LISTE = "redirect:/admin/entreprises";
    private static final String FORMULAIRE = "admin/entreprises/formulaire";

    private final EntrepriseService entreprises;

    public EntrepriseController(EntrepriseService entreprises) {
        this.entreprises = entreprises;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String recherche, Model model) {
        model.addAttribute("recherche", recherche);
        model.addAttribute("entreprises", entreprises.rechercher(recherche));
        return "admin/entreprises/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new EntrepriseForm());
        return FORMULAIRE;
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") EntrepriseForm form, BindingResult resultat,
                        RedirectAttributes redirection) {
        if (!Formulaires.enregistrer(resultat, () -> entreprises.creer(form))) {
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Entreprise ajoutée.");
        return LISTE;
    }

    @GetMapping("/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", entreprises.formulaire(id));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("form") EntrepriseForm form,
                              BindingResult resultat, RedirectAttributes redirection) {
        if (!Formulaires.enregistrer(resultat, () -> entreprises.modifier(id, form))) {
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées.");
        return LISTE;
    }

    @PostMapping("/{id}/suppression")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        try {
            entreprises.supprimer(id);
            redirection.addFlashAttribute("succes", "Entreprise supprimée.");
        } catch (RegleMetierException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return LISTE;
    }
}
