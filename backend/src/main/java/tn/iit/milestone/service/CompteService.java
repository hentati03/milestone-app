package tn.iit.milestone.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.iit.milestone.domain.Utilisateur;
import tn.iit.milestone.dto.CompteForm;
import tn.iit.milestone.exception.ChampInvalideException;
import tn.iit.milestone.repository.UtilisateurRepository;

/** Règles communes aux comptes étudiants et enseignants. */
@Component
class CompteService {

    /** Limite de l'algorithme BCrypt. */
    private static final int OCTETS_MAX = 72;

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;

    CompteService(UtilisateurRepository utilisateurs, PasswordEncoder encodeur) {
        this.utilisateurs = utilisateurs;
        this.encodeur = encodeur;
    }

    static String normaliserEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    /** @param id identifiant du compte modifié, ou null à la création */
    String emailDisponible(String saisie, Long id) {
        String email = normaliserEmail(saisie);
        utilisateurs.findByEmail(email).filter(u -> !u.getId().equals(id)).ifPresent(u -> {
            throw new ChampInvalideException("email", "Cette adresse est déjà utilisée par un autre compte.");
        });
        return email;
    }

    String hacherMotDePasseObligatoire(String motDePasse) {
        if (motDePasse == null || motDePasse.isBlank()) {
            throw new ChampInvalideException("motDePasse", "Choisissez un mot de passe initial.");
        }
        return hacher(motDePasse);
    }

    void modifierCompte(Utilisateur utilisateur, CompteForm form) {
        utilisateur.modifierIdentite(form.getNom().strip(), form.getPrenom().strip(),
                emailDisponible(form.getEmail(), utilisateur.getId()), form.isActif());
        if (form.getMotDePasse() != null && !form.getMotDePasse().isBlank()) {
            utilisateur.setMotDePasse(hacher(form.getMotDePasse()));
        }
    }

    static void remplir(CompteForm form, Utilisateur utilisateur) {
        form.setNom(utilisateur.getNom());
        form.setPrenom(utilisateur.getPrenom());
        form.setEmail(utilisateur.getEmail());
        form.setActif(utilisateur.isActif());
    }

    private String hacher(String motDePasse) {
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > OCTETS_MAX) {
            throw new ChampInvalideException("motDePasse", "Ce mot de passe est trop long.");
        }
        return encodeur.encode(motDePasse);
    }
}
