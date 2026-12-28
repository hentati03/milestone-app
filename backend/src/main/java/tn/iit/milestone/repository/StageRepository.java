package tn.iit.milestone.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.domain.StatutStage;
import tn.iit.milestone.dto.Comptage;

/** Les listes chargent en une requête tout ce qu'affiche un résumé de stage. */
public interface StageRepository extends JpaRepository<Stage, Long> {

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant", "etapes"})
    @Query("select s from Stage s order by s.dateDebut desc, s.id desc")
    List<Stage> findTous();

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant", "etapes"})
    List<Stage> findByEnseignantIdOrderByDateDebutDescIdDesc(Long enseignantId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant", "etapes"})
    List<Stage> findByEtudiantIdOrderByDateDebutDescIdDesc(Long etudiantId);

    Optional<Stage> findByIdAndEnseignantId(Long id, Long enseignantId);

    Optional<Stage> findByIdAndEtudiantId(Long id, Long etudiantId);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEtudiantIdAndStatut(Long etudiantId, StatutStage statut);

    boolean existsByEnseignantId(Long enseignantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    @Query("""
            select new tn.iit.milestone.dto.Comptage(e.nom, count(s))
            from Stage s join s.entreprise e
            where s.statut <> tn.iit.milestone.domain.StatutStage.ANNULE
            group by e.nom order by count(s) desc, e.nom
            """)
    List<Comptage> compterParEntreprise();

    @Query("""
            select new tn.iit.milestone.dto.Comptage(e.filiere, count(s))
            from Stage s join s.etudiant e
            where s.statut <> tn.iit.milestone.domain.StatutStage.ANNULE
            group by e.filiere order by count(s) desc, e.filiere
            """)
    List<Comptage> compterParFiliere();

    @Query("""
            select new tn.iit.milestone.dto.Comptage(concat(e.prenom, ' ', e.nom), count(s))
            from Enseignant e left join Stage s
                on s.enseignant = e and s.statut = tn.iit.milestone.domain.StatutStage.EN_COURS
            where e.actif = true
            group by e.id, e.prenom, e.nom order by count(s) desc, e.nom
            """)
    List<Comptage> compterStagesEnCoursParEnseignant();
}
