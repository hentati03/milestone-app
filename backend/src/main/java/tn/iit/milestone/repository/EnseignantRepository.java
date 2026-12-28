package tn.iit.milestone.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.milestone.domain.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    @Query("""
            select e from Enseignant e
            where lower(concat(e.prenom, ' ', e.nom, ' ', e.email, ' ', e.departement)) like lower(concat('%', :texte, '%'))
            order by e.nom, e.prenom
            """)
    List<Enseignant> rechercher(String texte);

    List<Enseignant> findByActifTrueOrderByNomAscPrenomAsc();
}
