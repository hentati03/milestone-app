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

@Entity
@Table(name = "livrable")
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id")
    private Stage stage;


    @Column(nullable = false)
    private String titre;

    private String url;

    private String description;

    @Column(name = "depose_le", nullable = false)
    private LocalDateTime deposeLe;

    protected Livrable() {
    }

    Livrable(Stage stage, String titre, String url, String description, LocalDateTime deposeLe) {
        this.stage = stage;
        this.titre = titre;
        this.url = url;
        this.description = description;
        this.deposeLe = deposeLe;
    }

    public Long getId() {
        return id;
    }

    public Stage getStage() {
        return stage;
    }

    public String getTitre() {
        return titre;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDeposeLe() {
        return deposeLe;
    }
}
