package tn.iit.milestone.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tn.iit.milestone.domain.Role;

/** Après connexion : pages SSR pour l'administrateur, interface CSR pour les deux autres rôles. */
@Component
public class RedirectionParRole implements AuthenticationSuccessHandler {

    public static String accueil(Role role) {
        return switch (role) {
            case ADMIN -> "/admin";
            case ENSEIGNANT -> "/espace/enseignant";
            case ETUDIANT -> "/espace/etudiant";
        };
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        CompteConnecte compte = (CompteConnecte) authentication.getPrincipal();
        response.sendRedirect(accueil(compte.getRole()));
    }
}
