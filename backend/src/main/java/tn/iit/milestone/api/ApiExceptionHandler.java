package tn.iit.milestone.api;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tn.iit.milestone.exception.ChampInvalideException;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.exception.RessourceIntrouvableException;

/** Erreurs de l'API au format RFC 9457. La propriété « erreurs » associe un message à chaque champ invalide. */
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> erreurs.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ProblemDetail probleme = probleme(HttpStatus.BAD_REQUEST, "Vérifiez les champs signalés.");
        probleme.setProperty("erreurs", erreurs);
        return ResponseEntity.badRequest().body(probleme);
    }

    @ExceptionHandler
    ProblemDetail introuvable(RessourceIntrouvableException ex) {
        return probleme(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler
    ProblemDetail champInvalide(ChampInvalideException ex) {
        ProblemDetail probleme = probleme(HttpStatus.BAD_REQUEST, ex.getMessage());
        probleme.setProperty("erreurs", Map.of(ex.getChamp(), ex.getMessage()));
        return probleme;
    }

    @ExceptionHandler
    ProblemDetail regleMetier(RegleMetierException ex) {
        return probleme(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    ProblemDetail modificationConcurrente() {
        return probleme(HttpStatus.CONFLICT, "Ces données viennent d'être modifiées. Rechargez la page.");
    }

    private static ProblemDetail probleme(HttpStatus statut, String message) {
        return ProblemDetail.forStatusAndDetail(statut, message);
    }
}
