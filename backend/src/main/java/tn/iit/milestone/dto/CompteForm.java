package tn.iit.milestone.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public abstract class CompteForm {

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 80)
    private String nom;

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 80)
    private String prenom;

    @NotBlank(message = "Champ obligatoire.")
    @Email(message = "Adresse e-mail invalide.")
    @Size(max = 160)
    private String email;

    @Pattern(regexp = "^$|^.{8,72}$", message = "Entre 8 et 72 caractères.")
    private String motDePasse;

    private boolean actif = true;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
