package tn.iit.milestone.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.milestone.domain.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    @EntityGraph(attributePaths = "stage")
    Optional<Livrable> findByIdAndStageEtudiantId(Long id, Long etudiantId);
}
