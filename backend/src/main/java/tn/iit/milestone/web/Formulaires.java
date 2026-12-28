package tn.iit.milestone.web;

import org.springframework.validation.BindingResult;
import tn.iit.milestone.exception.ChampInvalideException;
import tn.iit.milestone.exception.RegleMetierException;

final class Formulaires {

    private Formulaires() {
    }

    /**
     * Exécute l'enregistrement si la saisie est valide et reporte une règle métier refusée dans le formulaire.
     *
     * @return vrai si l'enregistrement a eu lieu
     */
    static boolean enregistrer(BindingResult resultat, Runnable action) {
        if (resultat.hasErrors()) {
            return false;
        }
        try {
            action.run();
            return true;
        } catch (ChampInvalideException ex) {
            resultat.rejectValue(ex.getChamp(), "metier", ex.getMessage());
        } catch (RegleMetierException ex) {
            resultat.reject("metier", ex.getMessage());
        }
        return false;
    }
}
