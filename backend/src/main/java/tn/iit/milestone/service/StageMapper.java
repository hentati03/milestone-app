package tn.iit.milestone.service;

import java.util.Comparator;
import java.util.List;
import tn.iit.milestone.domain.Avancement;
import tn.iit.milestone.domain.Enseignant;
import tn.iit.milestone.domain.Entreprise;
import tn.iit.milestone.domain.Etape;
import tn.iit.milestone.domain.Etudiant;
import tn.iit.milestone.domain.Livrable;
import tn.iit.milestone.domain.Observation;
import tn.iit.milestone.domain.Reunion;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.domain.StatutStage;
import tn.iit.milestone.dto.AvancementDto;
import tn.iit.milestone.dto.ContactDto;
import tn.iit.milestone.dto.EtapeDto;
import tn.iit.milestone.dto.LivrableDto;
import tn.iit.milestone.dto.ObservationDto;
import tn.iit.milestone.dto.ReunionDto;
import tn.iit.milestone.dto.StageDetailDto;
import tn.iit.milestone.dto.StageResumeDto;

/** Conversion des entités en DTO. À appeler dans une transaction (associations chargées à la demande). */
final class StageMapper {

    private StageMapper() {
    }

    static StageResumeDto versResume(Stage s) {
        return new StageResumeDto(s.getId(), s.getSujet(), s.getStatut(), s.getDateDebut(), s.getDateFin(),
                s.getProgression(), s.getEtudiant().getNomComplet(), s.getEtudiant().getFiliere(),
                s.getEntreprise().getNom(), s.getEnseignant() == null ? null : s.getEnseignant().getNomComplet(),
                versEtapes(s));
    }

    static StageDetailDto versDetail(Stage s) {
        return new StageDetailDto(s.getId(), s.getSujet(), s.getDescription(), s.getStatut(), s.getDateDebut(),
                s.getDateFin(), s.getProgression(), versContact(s.getEtudiant()), versContact(s.getEntreprise()),
                s.getEnseignant() == null ? null : versContact(s.getEnseignant()), versEtapes(s),
                s.getReunions().stream().sorted(Comparator.comparing(Reunion::getDateHeure).reversed())
                        .map(StageMapper::versDto).toList(),
                s.getObservations().stream().map(StageMapper::versDto).toList(),
                s.getAvancements().stream().map(StageMapper::versDto).toList(),
                s.getLivrables().stream().map(StageMapper::versDto).toList());
    }

    static ReunionDto versDto(Reunion r) {
        return new ReunionDto(r.getId(), r.getDateHeure(), r.getLieu(), r.getOrdreDuJour(), r.getCompteRendu(),
                r.getStatut());
    }

    static ObservationDto versDto(Observation o) {
        return new ObservationDto(o.getId(), o.getType(), o.getContenu(), o.getAuteur().getNomComplet(),
                o.getCreeeLe());
    }

    static AvancementDto versDto(Avancement a) {
        return new AvancementDto(a.getId(), a.getPourcentage(), a.getTravaux(), a.getDifficultes(), a.getDeclareLe());
    }

    static LivrableDto versDto(Livrable l) {
        return new LivrableDto(l.getId(), l.getTitre(), l.getUrl(), l.getDescription(), l.getDeposeLe());
    }

    private static List<EtapeDto> versEtapes(Stage s) {
        Etape courante = s.getStatut() == StatutStage.EN_COURS ? s.getEtapeCourante().orElse(null) : null;
        return s.getEtapes().stream()
                .map(e -> new EtapeDto(e.getId(), e.getOrdre(), e.getLibelle(), e.getDescription(), e.getStatut(),
                        e == courante, e.getMessageEtudiant(), e.getCommentaireEncadrant(), e.getSoumiseLe(),
                        e.getTraiteeLe()))
                .toList();
    }

    private static ContactDto versContact(Etudiant e) {
        return new ContactDto(e.getId(), e.getNomComplet(), e.getFiliere() + ", " + e.getNiveau(), e.getEmail(), null);
    }

    private static ContactDto versContact(Enseignant e) {
        return new ContactDto(e.getId(), e.getNomComplet(), e.getDepartement(), e.getEmail(), null);
    }

    private static ContactDto versContact(Entreprise e) {
        return new ContactDto(e.getId(), e.getNom(), e.getSecteur() + ", " + e.getVille(), e.getEmail(),
                e.getTelephone());
    }
}
