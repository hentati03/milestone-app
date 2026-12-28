package tn.iit.milestone.security;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import tn.iit.milestone.domain.Role;
import tn.iit.milestone.domain.Utilisateur;

/** Utilisateur placé en session. Ne contient pas l'entité JPA, seulement ce dont les contrôleurs ont besoin. */
public class CompteConnecte implements UserDetails {

    private final Long id;
    private final String email;
    private final String nomComplet;
    private final String motDePasse;
    private final Role role;
    private final boolean actif;

    public CompteConnecte(Utilisateur utilisateur) {
        this.id = utilisateur.getId();
        this.email = utilisateur.getEmail();
        this.nomComplet = utilisateur.getNomComplet();
        this.motDePasse = utilisateur.getMotDePasse();
        this.role = utilisateur.getRole();
        this.actif = utilisateur.isActif();
    }

    public Long getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public Role getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return motDePasse;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return actif;
    }
}
