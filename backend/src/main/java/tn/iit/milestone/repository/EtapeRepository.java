package tn.iit.milestone.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.milestone.domain.Etape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {

    @EntityGraph(attributePaths = "stage")
    Optional<Etape> findByIdAndStageEnseignantId(Long id, Long enseignantId);

    @EntityGraph(attributePaths = "stage")
    Optional<Etape> findByIdAndStageEtudiantId(Long id, Long etudiantId);
}
