package tn.iit.milestone.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.milestone.domain.Administrateur;

public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {
}
