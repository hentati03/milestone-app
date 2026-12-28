package tn.iit.milestone.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.config.PlanSuiviProperties;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.domain.StatutEtape;
import tn.iit.milestone.domain.StatutStage;
import tn.iit.milestone.dto.Comptage;
import tn.iit.milestone.dto.Statistiques;
import tn.iit.milestone.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class StatistiquesService {

    private final StageRepository stages;
    private final PlanSuiviProperties planSuivi;

    public StatistiquesService(StageRepository stages, PlanSuiviProperties planSuivi) {
        this.stages = stages;
        this.planSuivi = planSuivi;
    }

    public Statistiques calculer() {
        List<Stage> tous = stages.findTous();
        List<Stage> enCours = tous.stream().filter(s -> s.getStatut() == StatutStage.EN_COURS).toList();
        return new Statistiques(
                enCours.size(),
                tous.stream().filter(s -> s.getStatut() == StatutStage.TERMINE).count(),
                tous.stream().filter(s -> s.getStatut() == StatutStage.ANNULE).count(),
                enCours.stream().filter(s -> s.getEnseignant() == null).count(),
                enCours.stream().flatMap(s -> s.getEtapes().stream())
                        .filter(e -> e.getStatut() == StatutEtape.SOUMISE).count(),
                (int) Math.round(enCours.stream().mapToInt(Stage::getProgression).average().orElse(0)),
                compterParEtapeCourante(enCours),
                stages.compterParEntreprise(),
                stages.compterParFiliere(),
                stages.compterStagesEnCoursParEnseignant());
    }

    /** Suit l'ordre du plan de suivi, y compris les étapes où aucun stage ne se trouve. */
    private List<Comptage> compterParEtapeCourante(List<Stage> enCours) {
        Map<String, Long> comptes = new LinkedHashMap<>();
        planSuivi.etapes().forEach(e -> comptes.put(e.libelle(), 0L));
        enCours.forEach(s -> s.getEtapeCourante().ifPresent(e -> comptes.merge(e.getLibelle(), 1L, Long::sum)));
        return comptes.entrySet().stream().map(e -> new Comptage(e.getKey(), e.getValue())).toList();
    }
}
