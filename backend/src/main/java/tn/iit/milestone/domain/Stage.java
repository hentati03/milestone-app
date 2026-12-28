package tn.iit.milestone.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import tn.iit.milestone.exception.RegleMetierException;

/**
 * Racine du suivi : les étapes, réunions, observations, avancements et livrables
 * n'existent qu'à travers un stage.
 */
@Entity
@Table(name = "stage")
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sujet;

    private String description;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutStage statut = StatutStage.EN_COURS;

    @Column(nullable = false)
    private int progression;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre")
    private List<Etape> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateHeure desc")
    private List<Reunion> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("creeeLe desc, id desc")
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("declareLe desc, id desc")
    private List<Avancement> avancements = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("deposeLe desc, id desc")
    private List<Livrable> livrables = new ArrayList<>();

    @Version
    private long version;

    protected Stage() {
    }

    public Stage(String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
                 Etudiant etudiant, Entreprise entreprise) {
        this.etudiant = etudiant;
        modifier(sujet, description, dateDebut, dateFin, entreprise);
    }

    public void modifier(String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
                         Entreprise entreprise) {
        if (!dateFin.isAfter(dateDebut)) {
            throw new RegleMetierException("La date de fin doit être après la date de début.");
        }
        this.sujet = sujet;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.entreprise = entreprise;
    }

    public void ajouterEtape(String libelle, String description) {
        etapes.add(new Etape(this, etapes.size() + 1, libelle, description));
    }

    public void affecterEncadrant(Enseignant enseignant) {
        verifierEnCours();
        this.enseignant = enseignant;
    }

    public void annuler() {
        verifierEnCours();
        statut = StatutStage.ANNULE;
    }

    /** Première étape non validée : la seule sur laquelle l'étudiant peut travailler. */
    public Optional<Etape> getEtapeCourante() {
        return etapes.stream().filter(e -> e.getStatut() != StatutEtape.VALIDEE).findFirst();
    }

    /** Appelé par une étape qui vient d'être validée. */
    public void terminerSiToutEstValide() {
        if (getEtapeCourante().isEmpty()) {
            statut = StatutStage.TERMINE;
            progression = 100;
        }
    }

    public Avancement declarerAvancement(int pourcentage, String travaux, String difficultes, LocalDateTime date) {
        verifierEnCours();
        Avancement avancement = new Avancement(this, pourcentage, travaux, difficultes, date);
        avancements.addFirst(avancement);
        progression = pourcentage;
        return avancement;
    }

    public Livrable deposerLivrable(String titre, String url, String description, LocalDateTime date) {
        verifierEnCours();
        Livrable livrable = new Livrable(this, titre, url, description, date);
        livrables.addFirst(livrable);
        return livrable;
    }

    public void retirerLivrable(Livrable livrable) {
        verifierEnCours();
        livrables.remove(livrable);
    }

    public Observation ajouterObservation(TypeObservation type, String contenu, LocalDateTime date) {
        verifierEnCours();
        Observation observation = new Observation(this, enseignant, type, contenu, date);
        observations.addFirst(observation);
        return observation;
    }

    public Reunion planifierReunion(LocalDateTime dateHeure, String lieu, String ordreDuJour) {
        verifierEnCours();
        Reunion reunion = new Reunion(this, dateHeure, lieu, ordreDuJour);
        reunions.add(reunion);
        return reunion;
    }

    public void supprimerReunion(Reunion reunion) {
        verifierEnCours();
        reunions.remove(reunion);
    }

    public void verifierEnCours() {
        if (statut != StatutStage.EN_COURS) {
            throw new RegleMetierException(
                    "Ce stage est " + statut.getLibelle().toLowerCase() + " : il n'est plus modifiable.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getSujet() {
        return sujet;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public int getProgression() {
        return progression;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public List<Etape> getEtapes() {
        return Collections.unmodifiableList(etapes);
    }

    public List<Reunion> getReunions() {
        return Collections.unmodifiableList(reunions);
    }

    public List<Observation> getObservations() {
        return Collections.unmodifiableList(observations);
    }

    public List<Avancement> getAvancements() {
        return Collections.unmodifiableList(avancements);
    }

    public List<Livrable> getLivrables() {
        return Collections.unmodifiableList(livrables);
    }
}
