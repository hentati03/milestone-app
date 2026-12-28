package tn.iit.milestone.dto;

import tn.iit.milestone.domain.Role;

public record UtilisateurConnecteDto(Long id, String nomComplet, String email, Role role) {
}
