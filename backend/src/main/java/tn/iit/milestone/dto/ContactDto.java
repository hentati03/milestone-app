package tn.iit.milestone.dto;

/** Personne ou entreprise liée au stage. */
public record ContactDto(Long id, String nom, String precision, String email, String telephone) {
}
