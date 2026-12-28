package tn.iit.milestone.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "entreprise")
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Column(nullable = false)
    private String secteur;

    @Column(nullable = false)
    private String ville;

    private String adresse;

    @Column(name = "contact_nom")
    private String contactNom;

    private String email;

    private String telephone;

    protected Entreprise() {
    }

    public Entreprise(String nom, String secteur, String ville) {
        this.nom = nom;
        this.secteur = secteur;
        this.ville = ville;
    }

    public void modifier(String nom, String secteur, String ville, String adresse) {
        this.nom = nom;
        this.secteur = secteur;
        this.ville = ville;
        this.adresse = adresse;
    }

    public void modifierContact(String contactNom, String email, String telephone) {
        this.contactNom = contactNom;
        this.email = email;
        this.telephone = telephone;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getSecteur() {
        return secteur;
    }

    public String getVille() {
        return ville;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getContactNom() {
        return contactNom;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }
}
