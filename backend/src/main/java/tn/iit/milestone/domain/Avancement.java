package tn.iit.milestone.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Déclaration d'avancement faite par l'étudiant. */
@Entity
@Table(name = "avancement")
public class Avancement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id")
    private Stage stage;


    @Column(nullable = false)
    private int pourcentage;

    @Column(nullable = false)
    private String travaux;

    private String difficultes;

    @Column(name = "declare_le", nullable = false)
    private LocalDateTime declareLe;

    protected Avancement() {
    }

    Avancement(Stage stage, int pourcentage, String travaux, String difficultes, LocalDateTime declareLe) {
        this.stage = stage;
        this.pourcentage = pourcentage;
        this.travaux = travaux;
        this.difficultes = difficultes;
        this.declareLe = declareLe;
    }

    public Long getId() {
        return id;
    }

    public Stage getStage() {
        return stage;
    }

    public int getPourcentage() {
        return pourcentage;
    }

    public String getTravaux() {
        return travaux;
    }

    public String getDifficultes() {
        return difficultes;
    }

    public LocalDateTime getDeclareLe() {
        return declareLe;
    }
}
