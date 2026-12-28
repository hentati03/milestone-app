package tn.iit.milestone.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "etudiant")
public class Etudiant extends Utilisateur {

    @Column(nullable = false, unique = true)
    private String matricule;

    @Column(nullable = false)
    private String filiere;

    @Column(nullable = false)
    private String niveau;

    protected Etudiant() {
    }

    public Etudiant(String nom, String prenom, String email, String motDePasse,
                    String matricule, String filiere, String niveau) {
        super(nom, prenom, email, motDePasse);
        this.matricule = matricule;
        this.filiere = filiere;
        this.niveau = niveau;
    }

    @Override
    public Role getRole() {
        return Role.ETUDIANT;
    }

    public void modifierProfil(String matricule, String filiere, String niveau) {
        this.matricule = matricule;
        this.filiere = filiere;
        this.niveau = niveau;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public String getNiveau() {
        return niveau;
    }
}
