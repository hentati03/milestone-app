package tn.iit.milestone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EtudiantForm extends CompteForm {

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 30)
    private String matricule;

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 120)
    private String filiere;

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 60)
    private String niveau;

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}
