package tn.iit.milestone.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.exception.RessourceIntrouvableException;

/** Page d'erreur HTML pour les contrôleurs Thymeleaf. L'API a son propre gestionnaire. */
@ControllerAdvice(basePackageClasses = WebExceptionHandler.class)
public class WebExceptionHandler {

    @ExceptionHandler
    ModelAndView introuvable(RessourceIntrouvableException ex) {
        return page(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler
    ModelAndView regleMetier(RegleMetierException ex) {
        return page(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    ModelAndView modificationConcurrente() {
        return page(HttpStatus.CONFLICT, "Ces données viennent d'être modifiées. Revenez à la liste et réessayez.");
    }

    private static ModelAndView page(HttpStatus statut, String message) {
        ModelAndView vue = new ModelAndView("error", statut);
        vue.addObject("status", statut.value());
        vue.addObject("explication", message);
        return vue;
    }
}
