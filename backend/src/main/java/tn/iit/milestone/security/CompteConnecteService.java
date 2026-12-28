package tn.iit.milestone.security;

import java.util.Locale;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import tn.iit.milestone.repository.UtilisateurRepository;

@Service
public class CompteConnecteService implements UserDetailsService {

    private final UtilisateurRepository utilisateurs;

    public CompteConnecteService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return utilisateurs.findByEmail(email.strip().toLowerCase(Locale.ROOT))
                .map(CompteConnecte::new)
                .orElseThrow(() -> new UsernameNotFoundException("Compte inconnu"));
    }
}
