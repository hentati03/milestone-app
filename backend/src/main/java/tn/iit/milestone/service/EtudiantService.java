package tn.iit.milestone.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.domain.Etudiant;
import tn.iit.milestone.dto.EtudiantDto;
import tn.iit.milestone.dto.EtudiantForm;
import tn.iit.milestone.exception.ChampInvalideException;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.exception.RessourceIntrouvableException;
import tn.iit.milestone.repository.EtudiantRepository;
import tn.iit.milestone.repository.StageRepository;

@Service
@Transactional
public class EtudiantService {

    private final EtudiantRepository etudiants;
    private final StageRepository stages;
    private final CompteService comptes;

    public EtudiantService(EtudiantRepository etudiants, StageRepository stages, CompteService comptes) {
        this.etudiants = etudiants;
        this.stages = stages;
        this.comptes = comptes;
    }

    @Transactional(readOnly = true)
    public List<EtudiantDto> rechercher(String texte) {
        return etudiants.rechercher(texte.strip()).stream().map(EtudiantService::versDto).toList();
    }

    @Transactional(readOnly = true)
    public List<EtudiantDto> listerSansStageEnCours() {
        return etudiants.findSansStageEnCours().stream().map(EtudiantService::versDto).toList();
    }

    @Transactional(readOnly = true)
    public EtudiantForm formulaire(Long id) {
        Etudiant etudiant = trouver(id);
        EtudiantForm form = new EtudiantForm();
        CompteService.remplir(form, etudiant);
        form.setMatricule(etudiant.getMatricule());
        form.setFiliere(etudiant.getFiliere());
        form.setNiveau(etudiant.getNiveau());
        return form;
    }

    public Long creer(EtudiantForm form) {
        String matricule = matriculeDisponible(form.getMatricule(), null);
        return etudiants.save(new Etudiant(form.getNom().strip(), form.getPrenom().strip(),
                comptes.emailDisponible(form.getEmail(), null),
                comptes.hacherMotDePasseObligatoire(form.getMotDePasse()),
                matricule, form.getFiliere().strip(), form.getNiveau().strip())).getId();
    }

    public void modifier(Long id, EtudiantForm form) {
        Etudiant etudiant = trouver(id);
        String matricule = matriculeDisponible(form.getMatricule(), id);
        comptes.modifierCompte(etudiant, form);
        etudiant.modifierProfil(matricule, form.getFiliere().strip(), form.getNiveau().strip());
    }

    public void supprimer(Long id) {
        Etudiant etudiant = trouver(id);
        if (stages.existsByEtudiantId(id)) {
            throw new RegleMetierException(etudiant.getNomComplet()
                    + " a au moins un stage. Désactivez le compte au lieu de le supprimer.");
        }
        etudiants.delete(etudiant);
    }

    private Etudiant trouver(Long id) {
        return etudiants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Cet étudiant n'existe pas."));
    }

    private String matriculeDisponible(String saisie, Long id) {
        String matricule = saisie.strip().toUpperCase();
        etudiants.findByMatricule(matricule).filter(e -> !e.getId().equals(id)).ifPresent(e -> {
            throw new ChampInvalideException("matricule", "Ce matricule est déjà attribué.");
        });
        return matricule;
    }

    private static EtudiantDto versDto(Etudiant e) {
        return new EtudiantDto(e.getId(), e.getNomComplet(), e.getEmail(), e.getMatricule(), e.getFiliere(),
                e.getNiveau(), e.isActif());
    }
}
