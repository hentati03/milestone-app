package tn.iit.milestone.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.iit.milestone.exception.RegleMetierException;

/** Règles du suivi, sans Spring ni base de données. */
class StageTest {

    private static final LocalDateTime DATE = LocalDateTime.of(2027, 1, 15, 10, 0);

    private Stage stage;

    @BeforeEach
    void preparer() {
        stage = new Stage("Sujet", null, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 4, 1),
                new Etudiant("Nom", "Prénom", "e@milestone.test", "x", "M1", "GL", "3e"),
                new Entreprise("Entreprise", "Secteur", "Sfax"));
        stage.ajouterEtape("Cadrage", null);
        stage.ajouterEtape("Soutenance", null);
    }

    @Test
    void refuseUneDateDeFinAvantLeDebut() {
        assertThatThrownBy(() -> stage.modifier("Sujet", null, LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 1),
                stage.getEntreprise())).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void neSoumetQueLaPremiereEtapeNonValidee() {
        assertThatThrownBy(() -> stage.getEtapes().get(1).soumettre(null, DATE))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("précédente");
    }

    @Test
    void neValidePasUneEtapeNonSoumise() {
        assertThatThrownBy(() -> stage.getEtapes().getFirst().valider(null, DATE))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void permetDeSoumettreANouveauUneEtapeRenvoyee() {
        Etape etape = stage.getEtapes().getFirst();
        etape.soumettre("v1", DATE);
        etape.renvoyer("À détailler", DATE);
        assertThat(etape.getStatut()).isEqualTo(StatutEtape.A_REPRENDRE);

        etape.soumettre("v2", DATE);
        etape.valider(null, DATE);
        assertThat(stage.getEtapeCourante()).contains(stage.getEtapes().get(1));
    }

    @Test
    void termineLeStageQuandToutesLesEtapesSontValidees() {
        stage.getEtapes().forEach(e -> {
            e.soumettre(null, DATE);
            e.valider(null, DATE);
        });
        assertThat(stage.getStatut()).isEqualTo(StatutStage.TERMINE);
        assertThat(stage.getProgression()).isEqualTo(100);
        assertThatThrownBy(() -> stage.declarerAvancement(50, "x", null, DATE))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void figeUnStageAnnule() {
        stage.annuler();
        assertThatThrownBy(() -> stage.getEtapes().getFirst().soumettre(null, DATE))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("annulé");
    }
}
