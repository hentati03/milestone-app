package tn.iit.milestone.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.milestone.domain.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    @Query("""
            select e from Entreprise e
            where lower(concat(e.nom, ' ', e.secteur, ' ', e.ville)) like lower(concat('%', :texte, '%'))
            order by e.nom
            """)
    List<Entreprise> rechercher(String texte);

    Optional<Entreprise> findByNomIgnoreCase(String nom);
}
