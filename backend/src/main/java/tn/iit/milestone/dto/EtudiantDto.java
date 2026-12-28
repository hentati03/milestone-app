package tn.iit.milestone.dto;

public record EtudiantDto(Long id, String nomComplet, String email, String matricule, String filiere, String niveau,
                          boolean actif) {
}
