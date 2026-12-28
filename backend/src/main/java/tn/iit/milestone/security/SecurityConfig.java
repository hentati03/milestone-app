package tn.iit.milestone.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filtres(HttpSecurity http, RedirectionParRole redirectionParRole) throws Exception {
        var api = PathPatternRequestMatcher.withDefaults().matcher("/api/**");
        return http
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers("/login", "/assets/**", "/error", "/actuator/health/**").permitAll()
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/enseignant/**").hasRole("ENSEIGNANT")
                        .requestMatchers("/api/etudiant/**").hasRole("ETUDIANT")
                        .anyRequest().authenticated())
                .formLogin(connexion -> connexion.loginPage("/login").successHandler(redirectionParRole))
                .logout(deconnexion -> deconnexion.logoutSuccessUrl("/login?logout"))
                // Jeton CSRF dans un cookie lisible par Next.js ; Thymeleaf l'ajoute seul aux formulaires.
                .csrf(csrf -> csrf.spa())
                .exceptionHandling(erreurs -> erreurs
                        .defaultAuthenticationEntryPointFor(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), api)
                        .defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),
                                request -> !api.matches(request)))
                .build();
    }

    @Bean
    PasswordEncoder encodeurMotDePasse() {
        return new BCryptPasswordEncoder();
    }
}
