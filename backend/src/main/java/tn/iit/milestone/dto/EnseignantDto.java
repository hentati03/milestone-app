package tn.iit.milestone.dto;

public record EnseignantDto(Long id, String nomComplet, String email, String departement, String specialite,
                            boolean actif) {
}
