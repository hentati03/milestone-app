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
@Table(name = "observation")
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id")
    private Stage stage;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id")
    private Enseignant auteur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeObservation type;

    @Column(nullable = false)
    private String contenu;

    @Column(name = "creee_le", nullable = false)
    private LocalDateTime creeeLe;

    protected Observation() {
    }

    Observation(Stage stage, Enseignant auteur, TypeObservation type, String contenu, LocalDateTime creeeLe) {
        this.stage = stage;
        this.auteur = auteur;
        this.type = type;
        this.contenu = contenu;
        this.creeeLe = creeeLe;
    }

    public Long getId() {
        return id;
    }

    public Stage getStage() {
        return stage;
    }

    public Enseignant getAuteur() {
        return auteur;
    }

    public TypeObservation getType() {
        return type;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getCreeeLe() {
        return creeeLe;
    }
}
