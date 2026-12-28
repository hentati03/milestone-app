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
import tn.iit.milestone.dto.EtudiantForm;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.service.EtudiantService;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantController {

    private static final String LISTE = "redirect:/admin/etudiants";
    private static final String FORMULAIRE = "admin/etudiants/formulaire";

    private final EtudiantService etudiants;

    public EtudiantController(EtudiantService etudiants) {
        this.etudiants = etudiants;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String recherche, Model model) {
        model.addAttribute("recherche", recherche);
        model.addAttribute("etudiants", etudiants.rechercher(recherche));
        return "admin/etudiants/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new EtudiantForm());
        return FORMULAIRE;
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") EtudiantForm form, BindingResult resultat,
                        RedirectAttributes redirection) {
        if (!Formulaires.enregistrer(resultat, () -> etudiants.creer(form))) {
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Étudiant ajouté.");
        return LISTE;
    }

    @GetMapping("/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", etudiants.formulaire(id));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("form") EtudiantForm form,
                              BindingResult resultat, RedirectAttributes redirection) {
        if (!Formulaires.enregistrer(resultat, () -> etudiants.modifier(id, form))) {
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées.");
        return LISTE;
    }

    @PostMapping("/{id}/suppression")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        try {
            etudiants.supprimer(id);
            redirection.addFlashAttribute("succes", "Étudiant supprimé.");
        } catch (RegleMetierException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return LISTE;
    }
}
