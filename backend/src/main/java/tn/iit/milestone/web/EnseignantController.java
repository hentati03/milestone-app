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
import tn.iit.milestone.dto.EnseignantForm;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.service.EnseignantService;

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantController {

    private static final String LISTE = "redirect:/admin/enseignants";
    private static final String FORMULAIRE = "admin/enseignants/formulaire";

    private final EnseignantService enseignants;

    public EnseignantController(EnseignantService enseignants) {
        this.enseignants = enseignants;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String recherche, Model model) {
        model.addAttribute("recherche", recherche);
        model.addAttribute("enseignants", enseignants.rechercher(recherche));
        return "admin/enseignants/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new EnseignantForm());
        return FORMULAIRE;
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") EnseignantForm form, BindingResult resultat,
                        RedirectAttributes redirection) {
        if (!Formulaires.enregistrer(resultat, () -> enseignants.creer(form))) {
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Enseignant ajouté.");
        return LISTE;
    }

    @GetMapping("/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", enseignants.formulaire(id));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("form") EnseignantForm form,
                              BindingResult resultat, RedirectAttributes redirection) {
        if (!Formulaires.enregistrer(resultat, () -> enseignants.modifier(id, form))) {
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées.");
        return LISTE;
    }

    @PostMapping("/{id}/suppression")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        try {
            enseignants.supprimer(id);
            redirection.addFlashAttribute("succes", "Enseignant supprimé.");
        } catch (RegleMetierException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return LISTE;
    }
}
