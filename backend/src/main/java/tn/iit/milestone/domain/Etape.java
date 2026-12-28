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
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import tn.iit.milestone.exception.RegleMetierException;

/**
 * Étape de progression. Cycle de vie :
 * A_FAIRE → SOUMISE → VALIDEE, avec retour possible SOUMISE → A_REPRENDRE → SOUMISE.
 */
@Entity
@Table(name = "etape")
public class Etape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id")
    private Stage stage;

    @Column(nullable = false)
    private int ordre;

    @Column(nullable = false)
    private String libelle;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutEtape statut = StatutEtape.A_FAIRE;

    @Column(name = "message_etudiant")
    private String messageEtudiant;

    @Column(name = "commentaire_encadrant")
    private String commentaireEncadrant;

    @Column(name = "soumise_le")
    private LocalDateTime soumiseLe;

    @Column(name = "traitee_le")
    private LocalDateTime traiteeLe;

    @Version
    private long version;

    protected Etape() {
    }

    Etape(Stage stage, int ordre, String libelle, String description) {
        this.stage = stage;
        this.ordre = ordre;
        this.libelle = libelle;
        this.description = description;
    }

    public void soumettre(String message, LocalDateTime date) {
        stage.verifierEnCours();
        if (statut == StatutEtape.SOUMISE || statut == StatutEtape.VALIDEE) {
            throw new RegleMetierException("Cette étape a déjà été soumise.");
        }
        if (stage.getEtapeCourante().filter(e -> e == this).isEmpty()) {
            throw new RegleMetierException("L'étape précédente doit d'abord être validée.");
        }
        statut = StatutEtape.SOUMISE;
        messageEtudiant = message;
        soumiseLe = date;
    }

    public void valider(String commentaire, LocalDateTime date) {
        traiter(StatutEtape.VALIDEE, commentaire, date);
        stage.terminerSiToutEstValide();
    }

    public void renvoyer(String motif, LocalDateTime date) {
        traiter(StatutEtape.A_REPRENDRE, motif, date);
    }

    private void traiter(StatutEtape nouveauStatut, String commentaire, LocalDateTime date) {
        stage.verifierEnCours();
        if (statut != StatutEtape.SOUMISE) {
            throw new RegleMetierException("Seule une étape soumise par l'étudiant peut être traitée.");
        }
        statut = nouveauStatut;
        commentaireEncadrant = commentaire;
        traiteeLe = date;
    }

    public Long getId() {
        return id;
    }

    public Stage getStage() {
        return stage;
    }

    public int getOrdre() {
        return ordre;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    public StatutEtape getStatut() {
        return statut;
    }

    public String getMessageEtudiant() {
        return messageEtudiant;
    }

    public String getCommentaireEncadrant() {
        return commentaireEncadrant;
    }

    public LocalDateTime getSoumiseLe() {
        return soumiseLe;
    }

    public LocalDateTime getTraiteeLe() {
        return traiteeLe;
    }
}
