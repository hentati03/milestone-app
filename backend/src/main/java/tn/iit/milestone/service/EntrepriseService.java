package tn.iit.milestone.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.domain.Entreprise;
import tn.iit.milestone.dto.EntrepriseDto;
import tn.iit.milestone.dto.EntrepriseForm;
import tn.iit.milestone.exception.ChampInvalideException;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.exception.RessourceIntrouvableException;
import tn.iit.milestone.repository.EntrepriseRepository;
import tn.iit.milestone.repository.StageRepository;

@Service
@Transactional
public class EntrepriseService {

    private final EntrepriseRepository entreprises;
    private final StageRepository stages;

    public EntrepriseService(EntrepriseRepository entreprises, StageRepository stages) {
        this.entreprises = entreprises;
        this.stages = stages;
    }

    @Transactional(readOnly = true)
    public List<EntrepriseDto> rechercher(String texte) {
        return entreprises.rechercher(texte.strip()).stream().map(EntrepriseService::versDto).toList();
    }

    @Transactional(readOnly = true)
    public EntrepriseForm formulaire(Long id) {
        Entreprise entreprise = trouver(id);
        EntrepriseForm form = new EntrepriseForm();
        form.setNom(entreprise.getNom());
        form.setSecteur(entreprise.getSecteur());
        form.setVille(entreprise.getVille());
        form.setAdresse(entreprise.getAdresse());
        form.setContactNom(entreprise.getContactNom());
        form.setEmail(entreprise.getEmail());
        form.setTelephone(entreprise.getTelephone());
        return form;
    }

    public Long creer(EntrepriseForm form) {
        Entreprise entreprise = new Entreprise(nomDisponible(form.getNom(), null), form.getSecteur().strip(),
                form.getVille().strip());
        appliquer(form, entreprise, entreprise.getNom());
        return entreprises.save(entreprise).getId();
    }

    public void modifier(Long id, EntrepriseForm form) {
        Entreprise entreprise = trouver(id);
        appliquer(form, entreprise, nomDisponible(form.getNom(), id));
    }

    public void supprimer(Long id) {
        Entreprise entreprise = trouver(id);
        if (stages.existsByEntrepriseId(id)) {
            throw new RegleMetierException(entreprise.getNom() + " accueille au moins un stage : suppression impossible.");
        }
        entreprises.delete(entreprise);
    }

    private static void appliquer(EntrepriseForm form, Entreprise entreprise, String nom) {
        entreprise.modifier(nom, form.getSecteur().strip(), form.getVille().strip(),
                Textes.videEnNull(form.getAdresse()));
        entreprise.modifierContact(Textes.videEnNull(form.getContactNom()), Textes.videEnNull(form.getEmail()),
                Textes.videEnNull(form.getTelephone()));
    }

    private Entreprise trouver(Long id) {
        return entreprises.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Cette entreprise n'existe pas."));
    }

    private String nomDisponible(String saisie, Long id) {
        String nom = saisie.strip();
        entreprises.findByNomIgnoreCase(nom).filter(e -> !e.getId().equals(id)).ifPresent(e -> {
            throw new ChampInvalideException("nom", "Cette entreprise est déjà enregistrée.");
        });
        return nom;
    }

    private static EntrepriseDto versDto(Entreprise e) {
        return new EntrepriseDto(e.getId(), e.getNom(), e.getSecteur(), e.getVille(), e.getContactNom(), e.getEmail(),
                e.getTelephone());
    }
}
