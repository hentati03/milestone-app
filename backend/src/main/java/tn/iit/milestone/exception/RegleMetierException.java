package tn.iit.milestone.exception;

/** Opération refusée par une règle de gestion. Le message est affichable à l'utilisateur. */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
