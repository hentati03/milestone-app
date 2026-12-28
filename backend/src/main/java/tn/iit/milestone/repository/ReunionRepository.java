package tn.iit.milestone.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.milestone.domain.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    @EntityGraph(attributePaths = "stage")
    Optional<Reunion> findByIdAndStageEnseignantId(Long id, Long enseignantId);
}
