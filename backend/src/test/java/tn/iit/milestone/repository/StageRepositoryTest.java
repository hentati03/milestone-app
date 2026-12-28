package tn.iit.milestone.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import tn.iit.milestone.TestcontainersConfiguration;
import tn.iit.milestone.domain.Enseignant;
import tn.iit.milestone.domain.Entreprise;
import tn.iit.milestone.domain.Etudiant;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.domain.Utilisateur;
import tn.iit.milestone.dto.Comptage;

/** Persistance testée sur un vrai PostgreSQL, avec le schéma créé par Flyway. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class StageRepositoryTest {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private StageRepository stages;
    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private UtilisateurRepository utilisateurs;

    private Etudiant etudiant;
    private Enseignant encadrant;
    private Entreprise entreprise;

    @BeforeEach
    void preparer() {
        etudiant = em.persist(new Etudiant("Gharbi", "Yasmine", "y@milestone.test", "x", "GL-1", "Génie logiciel", "3e"));
        encadrant = em.persist(new Enseignant("Trabelsi", "Sami", "s@milestone.test", "x", "Informatique", null));
        entreprise = em.persist(new Entreprise("Nadhour", "Logiciel", "Sfax"));
    }

    @Test
    void enregistreLeStageAvecSesEtapesDansLOrdre() {
        Stage stage = nouveauStage();
        stage.declarerAvancement(30, "Travaux", null, LocalDateTime.now());
        Long id = stages.saveAndFlush(stage).getId();
        em.clear();

        Stage relu = stages.findByIdAndEnseignantId(id, encadrant.getId()).orElseThrow();
        assertThat(relu.getEtapes()).extracting("libelle").containsExactly("Cadrage", "Soutenance");
        assertThat(relu.getAvancements()).hasSize(1);
        assertThat(relu.getProgression()).isEqualTo(30);
    }

    @Test
    void neRetrouvePasLeStageDUnAutreEnseignant() {
        Long id = stages.saveAndFlush(nouveauStage()).getId();
        assertThat(stages.findByIdAndEnseignantId(id, encadrant.getId() + 1000)).isEmpty();
    }

    @Test
    void refuseDeuxStagesEnCoursPourLeMemeEtudiant() {
        stages.saveAndFlush(nouveauStage());
        assertThatThrownBy(() -> stages.saveAndFlush(nouveauStage()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void autoriseUnNouveauStageApresAnnulation() {
        Stage premier = stages.saveAndFlush(nouveauStage());
        assertThat(etudiants.findSansStageEnCours()).doesNotContain(etudiant);
        premier.annuler();
        stages.flush();
        assertThat(etudiants.findSansStageEnCours()).contains(etudiant);
        stages.saveAndFlush(nouveauStage());
        assertThat(stages.findByEtudiantIdOrderByDateDebutDescIdDesc(etudiant.getId())).hasSize(2);
    }

    @Test
    void chargeLesAssociationsDuResumeEnUneRequete() {
        stages.saveAndFlush(nouveauStage());
        em.clear();
        Stage relu = stages.findTous().getFirst();
        assertThat(Hibernate.isInitialized(relu.getEtudiant())).isTrue();
        assertThat(Hibernate.isInitialized(relu.getEntreprise())).isTrue();
        assertThat(relu.getEtapes()).hasSize(2);
    }

    @Test
    void compteLesStages() {
        em.persist(new Enseignant("Ferjani", "Hatem", "h@milestone.test", "x", "Réseaux", null));
        stages.saveAndFlush(nouveauStage());
        assertThat(stages.compterParEntreprise()).containsExactly(new Comptage("Nadhour", 1));
        assertThat(stages.compterParFiliere()).containsExactly(new Comptage("Génie logiciel", 1));
        assertThat(stages.compterStagesEnCoursParEnseignant())
                .containsExactly(new Comptage("Sami Trabelsi", 1), new Comptage("Hatem Ferjani", 0));
    }

    @Test
    void retrouveLeBonTypeDUtilisateurParEmail() {
        em.flush();
        em.clear();
        Utilisateur trouve = utilisateurs.findByEmail("s@milestone.test").orElseThrow();
        assertThat(trouve).isInstanceOf(Enseignant.class);
    }

    private Stage nouveauStage() {
        Stage stage = new Stage("Sujet", null, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 4, 1), etudiant, entreprise);
        stage.ajouterEtape("Cadrage", null);
        stage.ajouterEtape("Soutenance", null);
        stage.affecterEncadrant(encadrant);
        return stage;
    }
}
