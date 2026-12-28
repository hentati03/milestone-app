package tn.iit.milestone.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EntrepriseForm {

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 160)
    private String nom;

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 120)
    private String secteur;

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 80)
    private String ville;

    @Size(max = 255)
    private String adresse;

    @Size(max = 160)
    private String contactNom;

    @Email(message = "Adresse e-mail invalide.")
    @Size(max = 160)
    private String email;

    @Size(max = 30)
    private String telephone;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSecteur() {
        return secteur;
    }

    public void setSecteur(String secteur) {
        this.secteur = secteur;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getContactNom() {
        return contactNom;
    }

    public void setContactNom(String contactNom) {
        this.contactNom = contactNom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
