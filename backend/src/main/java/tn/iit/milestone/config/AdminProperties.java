package tn.iit.milestone.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Compte administrateur initial, à fournir par variables d'environnement hors démonstration. */
@ConfigurationProperties("milestone.admin")
public record AdminProperties(String email, String motDePasse) {
}
