package tn.iit.milestone.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.domain.Etape;
import tn.iit.milestone.domain.Livrable;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.dto.AvancementRequete;
import tn.iit.milestone.dto.LivrableRequete;
import tn.iit.milestone.dto.StageDetailDto;
import tn.iit.milestone.dto.StageResumeDto;
import tn.iit.milestone.exception.ChampInvalideException;
import tn.iit.milestone.exception.RessourceIntrouvableException;
import tn.iit.milestone.repository.EtapeRepository;
import tn.iit.milestone.repository.LivrableRepository;
import tn.iit.milestone.repository.StageRepository;

/** Cas d'usage de l'étudiant stagiaire, limités à ses propres stages. */
@Service
@Transactional
public class EspaceEtudiantService {

    private final StageRepository stages;
    private final EtapeRepository etapes;
    private final LivrableRepository livrables;
    private final Clock horloge;

    public EspaceEtudiantService(StageRepository stages, EtapeRepository etapes, LivrableRepository livrables,
                                 Clock horloge) {
        this.stages = stages;
        this.etapes = etapes;
        this.livrables = livrables;
        this.horloge = horloge;
    }

    @Transactional(readOnly = true)
    public List<StageResumeDto> listerStages(Long etudiantId) {
        return stages.findByEtudiantIdOrderByDateDebutDescIdDesc(etudiantId).stream()
                .map(StageMapper::versResume).toList();
    }

    @Transactional(readOnly = true)
    public StageDetailDto consulter(Long etudiantId, Long stageId) {
        return StageMapper.versDetail(stage(etudiantId, stageId));
    }

    public StageDetailDto declarerAvancement(Long etudiantId, Long stageId, AvancementRequete requete) {
        Stage stage = stage(etudiantId, stageId);
        stage.declarerAvancement(requete.pourcentage(), requete.travaux().strip(),
                Textes.videEnNull(requete.difficultes()), maintenant());
        return aJour(stage);
    }

    public StageDetailDto deposerLivrable(Long etudiantId, Long stageId, LivrableRequete requete) {
        String url = Textes.videEnNull(requete.url());
        String description = Textes.videEnNull(requete.description());
        if (url == null && description == null) {
            throw new ChampInvalideException("url", "Ajoutez un lien ou une description.");
        }
        Stage stage = stage(etudiantId, stageId);
        stage.deposerLivrable(requete.titre().strip(), url, description, maintenant());
        return aJour(stage);
    }

    public StageDetailDto retirerLivrable(Long etudiantId, Long livrableId) {
        Livrable livrable = livrables.findByIdAndStageEtudiantId(livrableId, etudiantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Ce livrable n'existe pas."));
        Stage stage = livrable.getStage();
        stage.retirerLivrable(livrable);
        return aJour(stage);
    }

    public StageDetailDto soumettreEtape(Long etudiantId, Long etapeId, String message) {
        Etape etape = etapes.findByIdAndStageEtudiantId(etapeId, etudiantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Cette étape n'existe pas."));
        etape.soumettre(Textes.videEnNull(message), maintenant());
        return aJour(etape.getStage());
    }

    private StageDetailDto aJour(Stage stage) {
        stages.flush();
        return StageMapper.versDetail(stage);
    }

    private LocalDateTime maintenant() {
        return LocalDateTime.now(horloge);
    }

    private Stage stage(Long etudiantId, Long id) {
        return stages.findByIdAndEtudiantId(id, etudiantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Ce stage n'existe pas."));
    }
}
