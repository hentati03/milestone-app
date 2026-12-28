package tn.iit.milestone.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import tn.iit.milestone.domain.Administrateur;
import tn.iit.milestone.repository.AdministrateurRepository;

/** Crée le premier administrateur à partir de MILESTONE_ADMIN_EMAIL et MILESTONE_ADMIN_PASSWORD. */
@Component
@Order(2)
class InitialisationAdmin implements ApplicationRunner {

    private final AdministrateurRepository administrateurs;
    private final PasswordEncoder encodeur;
    private final AdminProperties admin;

    InitialisationAdmin(AdministrateurRepository administrateurs, PasswordEncoder encodeur, AdminProperties admin) {
        this.administrateurs = administrateurs;
        this.encodeur = encodeur;
        this.admin = admin;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (administrateurs.count() == 0 && StringUtils.hasText(admin.email())
                && StringUtils.hasText(admin.motDePasse())) {
            administrateurs.save(new Administrateur("Pédagogique", "Administrateur",
                    admin.email().strip().toLowerCase(), encodeur.encode(admin.motDePasse())));
        }
    }
}
