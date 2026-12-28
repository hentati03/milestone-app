package tn.iit.milestone.exception;

/** Ressource inexistante, ou à laquelle l'utilisateur connecté n'a pas accès. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
