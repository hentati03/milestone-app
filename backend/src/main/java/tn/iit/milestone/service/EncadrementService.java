package tn.iit.milestone.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.domain.Etape;
import tn.iit.milestone.domain.Reunion;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.domain.StatutReunion;
import tn.iit.milestone.dto.ObservationRequete;
import tn.iit.milestone.dto.ReunionRequete;
import tn.iit.milestone.dto.StageDetailDto;
import tn.iit.milestone.dto.StageResumeDto;
import tn.iit.milestone.exception.RessourceIntrouvableException;
import tn.iit.milestone.repository.EtapeRepository;
import tn.iit.milestone.repository.ReunionRepository;
import tn.iit.milestone.repository.StageRepository;

/**
 * Cas d'usage de l'enseignant encadrant. Chaque recherche filtre sur l'enseignant :
 * un stage encadré par un collègue se comporte comme un stage inexistant.
 * Chaque écriture renvoie le stage à jour, pour que l'interface se rafraîchisse en un appel.
 */
@Service
@Transactional
public class EncadrementService {

    private final StageRepository stages;
    private final EtapeRepository etapes;
    private final ReunionRepository reunions;
    private final Clock horloge;

    public EncadrementService(StageRepository stages, EtapeRepository etapes, ReunionRepository reunions,
                              Clock horloge) {
        this.stages = stages;
        this.etapes = etapes;
        this.reunions = reunions;
        this.horloge = horloge;
    }

    @Transactional(readOnly = true)
    public List<StageResumeDto> listerStages(Long enseignantId) {
        return stages.findByEnseignantIdOrderByDateDebutDescIdDesc(enseignantId).stream()
                .map(StageMapper::versResume).toList();
    }

    @Transactional(readOnly = true)
    public StageDetailDto consulter(Long enseignantId, Long stageId) {
        return StageMapper.versDetail(stage(enseignantId, stageId));
    }

    public StageDetailDto validerEtape(Long enseignantId, Long etapeId, String commentaire) {
        Etape etape = etape(enseignantId, etapeId);
        etape.valider(Textes.videEnNull(commentaire), maintenant());
        return aJour(etape.getStage());
    }

    public StageDetailDto renvoyerEtape(Long enseignantId, Long etapeId, String motif) {
        Etape etape = etape(enseignantId, etapeId);
        etape.renvoyer(motif.strip(), maintenant());
        return aJour(etape.getStage());
    }

    public StageDetailDto ajouterObservation(Long enseignantId, Long stageId, ObservationRequete requete) {
        Stage stage = stage(enseignantId, stageId);
        stage.ajouterObservation(requete.type(), requete.contenu().strip(), maintenant());
        return aJour(stage);
    }

    public StageDetailDto planifierReunion(Long enseignantId, Long stageId, ReunionRequete requete) {
        Stage stage = stage(enseignantId, stageId);
        stage.planifierReunion(requete.dateHeure(), requete.lieu().strip(), requete.ordreDuJour().strip());
        return aJour(stage);
    }

    public StageDetailDto modifierReunion(Long enseignantId, Long reunionId, ReunionRequete requete) {
        Reunion reunion = reunion(enseignantId, reunionId);
        StatutReunion statut = requete.statut() == null ? reunion.getStatut() : requete.statut();
        reunion.modifier(requete.dateHeure(), requete.lieu().strip(), requete.ordreDuJour().strip(), statut,
                Textes.videEnNull(requete.compteRendu()));
        return aJour(reunion.getStage());
    }

    public StageDetailDto supprimerReunion(Long enseignantId, Long reunionId) {
        Reunion reunion = reunion(enseignantId, reunionId);
        Stage stage = reunion.getStage();
        stage.supprimerReunion(reunion);
        return aJour(stage);
    }

    /** Écrit les nouvelles lignes avant la conversion, pour que leurs identifiants soient connus. */
    private StageDetailDto aJour(Stage stage) {
        stages.flush();
        return StageMapper.versDetail(stage);
    }

    private LocalDateTime maintenant() {
        return LocalDateTime.now(horloge);
    }

    private Stage stage(Long enseignantId, Long id) {
        return stages.findByIdAndEnseignantId(id, enseignantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Ce stage ne fait pas partie de vos encadrements."));
    }

    private Etape etape(Long enseignantId, Long id) {
        return etapes.findByIdAndStageEnseignantId(id, enseignantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Cette étape ne fait pas partie de vos encadrements."));
    }

    private Reunion reunion(Long enseignantId, Long id) {
        return reunions.findByIdAndStageEnseignantId(id, enseignantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Cette réunion n'existe pas."));
    }
}
