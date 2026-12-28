package tn.iit.milestone.exception;

/** Règle de gestion liée à un champ précis d'un formulaire (exemple : e-mail déjà utilisé). */
public class ChampInvalideException extends RegleMetierException {

    private final String champ;

    public ChampInvalideException(String champ, String message) {
        super(message);
        this.champ = champ;
    }

    public String getChamp() {
        return champ;
    }
}
