package tn.iit.milestone.domain;

public enum StatutEtape {
    A_FAIRE("À faire"),
    SOUMISE("À valider"),
    A_REPRENDRE("À reprendre"),
    VALIDEE("Validée");

    private final String libelle;

    StatutEtape(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
