package tn.iit.milestone.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.domain.Enseignant;
import tn.iit.milestone.dto.EnseignantDto;
import tn.iit.milestone.dto.EnseignantForm;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.exception.RessourceIntrouvableException;
import tn.iit.milestone.repository.EnseignantRepository;
import tn.iit.milestone.repository.StageRepository;

@Service
@Transactional
public class EnseignantService {

    private final EnseignantRepository enseignants;
    private final StageRepository stages;
    private final CompteService comptes;

    public EnseignantService(EnseignantRepository enseignants, StageRepository stages, CompteService comptes) {
        this.enseignants = enseignants;
        this.stages = stages;
        this.comptes = comptes;
    }

    @Transactional(readOnly = true)
    public List<EnseignantDto> rechercher(String texte) {
        return enseignants.rechercher(texte.strip()).stream().map(EnseignantService::versDto).toList();
    }

    @Transactional(readOnly = true)
    public List<EnseignantDto> listerActifs() {
        return enseignants.findByActifTrueOrderByNomAscPrenomAsc().stream().map(EnseignantService::versDto).toList();
    }

    @Transactional(readOnly = true)
    public EnseignantForm formulaire(Long id) {
        Enseignant enseignant = trouver(id);
        EnseignantForm form = new EnseignantForm();
        CompteService.remplir(form, enseignant);
        form.setDepartement(enseignant.getDepartement());
        form.setSpecialite(enseignant.getSpecialite());
        return form;
    }

    public Long creer(EnseignantForm form) {
        return enseignants.save(new Enseignant(form.getNom().strip(), form.getPrenom().strip(),
                comptes.emailDisponible(form.getEmail(), null),
                comptes.hacherMotDePasseObligatoire(form.getMotDePasse()),
                form.getDepartement().strip(), Textes.videEnNull(form.getSpecialite()))).getId();
    }

    public void modifier(Long id, EnseignantForm form) {
        Enseignant enseignant = trouver(id);
        comptes.modifierCompte(enseignant, form);
        enseignant.modifierProfil(form.getDepartement().strip(), Textes.videEnNull(form.getSpecialite()));
    }

    public void supprimer(Long id) {
        Enseignant enseignant = trouver(id);
        if (stages.existsByEnseignantId(id)) {
            throw new RegleMetierException(enseignant.getNomComplet()
                    + " encadre au moins un stage. Désactivez le compte au lieu de le supprimer.");
        }
        enseignants.delete(enseignant);
    }

    private Enseignant trouver(Long id) {
        return enseignants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Cet enseignant n'existe pas."));
    }

    private static EnseignantDto versDto(Enseignant e) {
        return new EnseignantDto(e.getId(), e.getNomComplet(), e.getEmail(), e.getDepartement(), e.getSpecialite(),
                e.isActif());
    }
}
