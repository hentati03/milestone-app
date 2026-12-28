package tn.iit.milestone.domain;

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
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "reunion")
public class Reunion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id")
    private Stage stage;


    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    /** Salle ou lien de visioconférence. */
    @Column(nullable = false)
    private String lieu;

    @Column(name = "ordre_du_jour", nullable = false)
    private String ordreDuJour;

    @Column(name = "compte_rendu")
    private String compteRendu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReunion statut = StatutReunion.PLANIFIEE;

    protected Reunion() {
    }

    Reunion(Stage stage, LocalDateTime dateHeure, String lieu, String ordreDuJour) {
        this.stage = stage;
        this.dateHeure = dateHeure;
        this.lieu = lieu;
        this.ordreDuJour = ordreDuJour;
    }

    public void modifier(LocalDateTime dateHeure, String lieu, String ordreDuJour,
                         StatutReunion statut, String compteRendu) {
        stage.verifierEnCours();
        this.dateHeure = dateHeure;
        this.lieu = lieu;
        this.ordreDuJour = ordreDuJour;
        this.statut = statut;
        this.compteRendu = compteRendu;
    }

    public Long getId() {
        return id;
    }

    public Stage getStage() {
        return stage;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public String getLieu() {
        return lieu;
    }

    public String getOrdreDuJour() {
        return ordreDuJour;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public StatutReunion getStatut() {
        return statut;
    }
}
