package tn.iit.milestone.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.config.PlanSuiviProperties;
import tn.iit.milestone.domain.Enseignant;
import tn.iit.milestone.domain.Entreprise;
import tn.iit.milestone.domain.Etudiant;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.domain.StatutStage;
import tn.iit.milestone.dto.StageDetailDto;
import tn.iit.milestone.dto.StageForm;
import tn.iit.milestone.dto.StageResumeDto;
import tn.iit.milestone.exception.ChampInvalideException;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.exception.RessourceIntrouvableException;
import tn.iit.milestone.repository.EnseignantRepository;
import tn.iit.milestone.repository.EntrepriseRepository;
import tn.iit.milestone.repository.EtudiantRepository;
import tn.iit.milestone.repository.StageRepository;

/** Gestion administrative des stages et affectation des encadrants. */
@Service
@Transactional
public class StageService {

    private final StageRepository stages;
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;
    private final PlanSuiviProperties planSuivi;

    public StageService(StageRepository stages, EtudiantRepository etudiants, EnseignantRepository enseignants,
                        EntrepriseRepository entreprises, PlanSuiviProperties planSuivi) {
        this.stages = stages;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.planSuivi = planSuivi;
    }

    /**
     * @param statut        null pour tous les statuts
     * @param sansEncadrant vrai pour ne garder que les stages sans enseignant affecté
     */
    @Transactional(readOnly = true)
    public List<StageResumeDto> lister(StatutStage statut, boolean sansEncadrant) {
        return stages.findTous().stream()
                .filter(s -> statut == null || s.getStatut() == statut)
                .filter(s -> !sansEncadrant || s.getEnseignant() == null)
                .map(StageMapper::versResume)
                .toList();
    }

    @Transactional(readOnly = true)
    public StageDetailDto consulter(Long id) {
        return StageMapper.versDetail(trouver(id));
    }

    @Transactional(readOnly = true)
    public StageForm formulaire(Long id) {
        Stage stage = trouver(id);
        StageForm form = new StageForm();
        form.setSujet(stage.getSujet());
        form.setDescription(stage.getDescription());
        form.setDateDebut(stage.getDateDebut());
        form.setDateFin(stage.getDateFin());
        form.setEtudiantId(stage.getEtudiant().getId());
        form.setEntrepriseId(stage.getEntreprise().getId());
        form.setEnseignantId(stage.getEnseignant() == null ? null : stage.getEnseignant().getId());
        return form;
    }

    public Long creer(StageForm form) {
        verifierDates(form);
        Etudiant etudiant = etudiants.findById(form.getEtudiantId()).filter(Etudiant::isActif)
                .orElseThrow(() -> new ChampInvalideException("etudiantId", "Cet étudiant n'est pas disponible."));
        if (stages.existsByEtudiantIdAndStatut(etudiant.getId(), StatutStage.EN_COURS)) {
            throw new ChampInvalideException("etudiantId", "Cet étudiant a déjà un stage en cours.");
        }
        Stage stage = new Stage(form.getSujet().strip(), Textes.videEnNull(form.getDescription()),
                form.getDateDebut(), form.getDateFin(), etudiant, entreprise(form));
        planSuivi.etapes().forEach(e -> stage.ajouterEtape(e.libelle(), e.description()));
        if (form.getEnseignantId() != null) {
            stage.affecterEncadrant(enseignantActif(form.getEnseignantId()));
        }
        return stages.save(stage).getId();
    }

    /** L'étudiant ne change pas : son historique de suivi est rattaché au stage. */
    public void modifier(Long id, StageForm form) {
        verifierDates(form);
        Stage stage = trouver(id);
        stage.verifierEnCours();
        stage.modifier(form.getSujet().strip(), Textes.videEnNull(form.getDescription()), form.getDateDebut(),
                form.getDateFin(), entreprise(form));
        affecter(stage, form.getEnseignantId());
    }

    /** @param enseignantId null pour retirer l'encadrant */
    public void affecterEncadrant(Long id, Long enseignantId) {
        affecter(trouver(id), enseignantId);
    }

    public void annuler(Long id) {
        trouver(id).annuler();
    }

    private void affecter(Stage stage, Long enseignantId) {
        Long actuel = stage.getEnseignant() == null ? null : stage.getEnseignant().getId();
        if (enseignantId == null) {
            stage.affecterEncadrant(null);
        } else if (!enseignantId.equals(actuel)) {
            stage.affecterEncadrant(enseignantActif(enseignantId));
        }
    }

    private static void verifierDates(StageForm form) {
        if (!form.getDateFin().isAfter(form.getDateDebut())) {
            throw new ChampInvalideException("dateFin", "La date de fin doit être après la date de début.");
        }
    }

    private Stage trouver(Long id) {
        return stages.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Ce stage n'existe pas."));
    }

    private Entreprise entreprise(StageForm form) {
        return entreprises.findById(form.getEntrepriseId())
                .orElseThrow(() -> new ChampInvalideException("entrepriseId", "Cette entreprise n'existe plus."));
    }

    private Enseignant enseignantActif(Long id) {
        return enseignants.findById(id).filter(Enseignant::isActif)
                .orElseThrow(() -> new RegleMetierException("Cet enseignant n'est pas disponible."));
    }
}
