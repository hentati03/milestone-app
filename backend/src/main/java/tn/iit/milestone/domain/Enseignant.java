package tn.iit.milestone.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "enseignant")
public class Enseignant extends Utilisateur {

    @Column(nullable = false)
    private String departement;

    private String specialite;

    protected Enseignant() {
    }

    public Enseignant(String nom, String prenom, String email, String motDePasse,
                      String departement, String specialite) {
        super(nom, prenom, email, motDePasse);
        this.departement = departement;
        this.specialite = specialite;
    }

    @Override
    public Role getRole() {
        return Role.ENSEIGNANT;
    }

    public void modifierProfil(String departement, String specialite) {
        this.departement = departement;
        this.specialite = specialite;
    }

    public String getDepartement() {
        return departement;
    }

    public String getSpecialite() {
        return specialite;
    }
}
