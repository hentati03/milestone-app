package tn.iit.milestone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EnseignantForm extends CompteForm {

    @NotBlank(message = "Champ obligatoire.")
    @Size(max = 120)
    private String departement;

    @Size(max = 120)
    private String specialite;

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }
}
