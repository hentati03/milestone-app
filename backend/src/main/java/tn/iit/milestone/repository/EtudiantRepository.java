package tn.iit.milestone.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.milestone.domain.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    @Query("""
            select e from Etudiant e
            where lower(concat(e.prenom, ' ', e.nom, ' ', e.email, ' ', e.matricule, ' ', e.filiere)) like lower(concat('%', :texte, '%'))
            order by e.nom, e.prenom
            """)
    List<Etudiant> rechercher(String texte);

    Optional<Etudiant> findByMatricule(String matricule);

    /** Étudiants actifs auxquels un nouveau stage peut être attribué. */
    @Query("""
            select e from Etudiant e
            where e.actif = true and not exists (
                select s from Stage s
                where s.etudiant = e and s.statut = tn.iit.milestone.domain.StatutStage.EN_COURS)
            order by e.nom, e.prenom
            """)
    List<Etudiant> findSansStageEnCours();
}
