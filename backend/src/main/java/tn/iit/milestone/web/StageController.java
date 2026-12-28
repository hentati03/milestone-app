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
import tn.iit.milestone.domain.StatutStage;
import tn.iit.milestone.dto.StageForm;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.service.EnseignantService;
import tn.iit.milestone.service.EntrepriseService;
import tn.iit.milestone.service.EtudiantService;
import tn.iit.milestone.service.StageService;

@Controller
@RequestMapping("/admin/stages")
public class StageController {

    private final StageService stages;
    private final EtudiantService etudiants;
    private final EnseignantService enseignants;
    private final EntrepriseService entreprises;

    public StageController(StageService stages, EtudiantService etudiants, EnseignantService enseignants,
                           EntrepriseService entreprises) {
        this.stages = stages;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
    }

    @GetMapping
    public String lister(@RequestParam(required = false) StatutStage statut,
                         @RequestParam(defaultValue = "false") boolean sansEncadrant, Model model) {
        model.addAttribute("statut", statut);
        model.addAttribute("sansEncadrant", sansEncadrant);
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("stages", stages.lister(statut, sansEncadrant));
        return "admin/stages/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new StageForm());
        return formulaire(null, model);
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") StageForm form, BindingResult resultat, Model model,
                        RedirectAttributes redirection) {
        if (!Formulaires.enregistrer(resultat, () -> stages.creer(form))) {
            return formulaire(null, model);
        }
        redirection.addFlashAttribute("succes", "Stage créé avec ses étapes de suivi.");
        return "redirect:/admin/stages";
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable Long id, Model model) {
        model.addAttribute("stage", stages.consulter(id));
        model.addAttribute("enseignants", enseignants.listerActifs());
        return "admin/stages/detail";
    }

    @GetMapping("/{id}/modification")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", stages.formulaire(id));
        return formulaire(id, model);
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("form") StageForm form,
                              BindingResult resultat, Model model, RedirectAttributes redirection) {
        if (!Formulaires.enregistrer(resultat, () -> stages.modifier(id, form))) {
            return formulaire(id, model);
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées.");
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/encadrant")
    public String affecter(@PathVariable Long id, @RequestParam(required = false) Long enseignantId,
                           RedirectAttributes redirection) {
        try {
            stages.affecterEncadrant(id, enseignantId);
            redirection.addFlashAttribute("succes", enseignantId == null ? "Encadrant retiré." : "Encadrant affecté.");
        } catch (RegleMetierException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/annulation")
    public String annuler(@PathVariable Long id, RedirectAttributes redirection) {
        try {
            stages.annuler(id);
            redirection.addFlashAttribute("succes", "Stage annulé.");
        } catch (RegleMetierException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/admin/stages/" + id;
    }

    /** @param id stage modifié, ou null à la création */
    private String formulaire(Long id, Model model) {
        model.addAttribute("stage", id == null ? null : stages.consulter(id));
        model.addAttribute("etudiants", etudiants.listerSansStageEnCours());
        model.addAttribute("enseignants", enseignants.listerActifs());
        model.addAttribute("entreprises", entreprises.rechercher(""));
        return "admin/stages/formulaire";
    }
}
