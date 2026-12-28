package tn.iit.milestone.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.TestcontainersConfiguration;
import tn.iit.milestone.domain.Etape;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.domain.StatutEtape;
import tn.iit.milestone.repository.StageRepository;

/** Application complète sur les données de démonstration : sécurité, SSR et API. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Import(TestcontainersConfiguration.class)
@Transactional
class ApplicationTest {

    private static final String ADMIN = "admin@milestone.test";
    private static final String SAMI = "enseignant@milestone.test";
    private static final String INES = "ines.chaabane@milestone.test";
    private static final String YASMINE = "etudiant@milestone.test";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserDetailsService comptes;
    @Autowired
    private StageRepository stages;

    @ParameterizedTest
    @CsvSource({ADMIN + ",/admin", SAMI + ",/espace/enseignant", YASMINE + ",/espace/etudiant"})
    void redirigeChaqueRoleVersSonEspace(String email, String destination) throws Exception {
        mvc.perform(formLogin().user(email).password("milestone-demo")).andExpect(redirectedUrl(destination));
    }

    @Test
    void refuseUnMauvaisMotDePasse() throws Exception {
        mvc.perform(formLogin().user(ADMIN).password("faux")).andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void afficheLaPageDeConnexionEtSesMessages() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("message--erreur"))));
        mvc.perform(get("/login").param("error", "")).andExpect(status().isOk())
                .andExpect(content().string(containsString("incorrect")));
        mvc.perform(get("/login").param("logout", "")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Vous êtes déconnecté.")));
    }

    @Test
    void lApiRepond401SansSessionEtLesPagesRedirigent() throws Exception {
        mvc.perform(get("/api/moi")).andExpect(status().isUnauthorized());
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    void cloisonneLesRoles() throws Exception {
        mvc.perform(get("/admin").with(user(compte(YASMINE)))).andExpect(status().isForbidden());
        mvc.perform(get("/api/enseignant/stages").with(user(compte(YASMINE)))).andExpect(status().isForbidden());
        mvc.perform(get("/api/etudiant/stages").with(user(compte(SAMI)))).andExpect(status().isForbidden());
    }

    @Test
    void exigeLeJetonCsrf() throws Exception {
        mvc.perform(post("/api/etudiant/stages/1/avancements").with(user(compte(YASMINE)))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/admin", "/admin/stages", "/admin/stages?sansEncadrant=true", "/admin/stages/nouveau",
            "/admin/etudiants", "/admin/etudiants?recherche=gharbi", "/admin/etudiants/nouveau",
            "/admin/enseignants", "/admin/enseignants/nouveau", "/admin/entreprises", "/admin/entreprises/nouveau"})
    void afficheLesPagesDAdministration(String url) throws Exception {
        mvc.perform(get(url).with(user(compte(ADMIN)))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Leila Mansour")));
    }

    @Test
    void afficheLeDetailEtLaModificationDUnStage() throws Exception {
        Long id = stageDe(YASMINE).getId();
        mvc.perform(get("/admin/stages/{id}", id).with(user(compte(ADMIN)))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Yasmine Gharbi")));
        mvc.perform(get("/admin/stages/{id}/modification", id).with(user(compte(ADMIN)))).andExpect(status().isOk());
        mvc.perform(get("/admin/stages/999999").with(user(compte(ADMIN)))).andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Ce stage n&#39;existe pas.")));
    }

    @Test
    void signaleLesErreursDuFormulaire() throws Exception {
        mvc.perform(post("/admin/etudiants").with(user(compte(ADMIN))).with(csrf())
                        .param("nom", "").param("email", "pas-un-email"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "nom", "email", "matricule"));
        mvc.perform(post("/admin/etudiants").with(user(compte(ADMIN))).with(csrf())
                        .param("nom", "Doublon").param("prenom", "Test").param("email", YASMINE)
                        .param("motDePasse", "motdepasse").param("matricule", "GL-9999").param("filiere", "GL")
                        .param("niveau", "3e"))
                .andExpect(model().attributeHasFieldErrors("form", "email"));
    }

    @Test
    void creeUnStageAvecLePlanDeSuivi() throws Exception {
        Stage modele = stageDe(YASMINE);
        String mehdi = String.valueOf(((tn.iit.milestone.security.CompteConnecte) compte("mehdi.zouari@milestone.test")).getId());
        mvc.perform(post("/admin/stages").with(user(compte(ADMIN))).with(csrf())
                        .param("sujet", "Nouveau sujet").param("dateDebut", "2027-02-01").param("dateFin", "2027-05-31")
                        .param("etudiantId", mehdi).param("enseignantId", "")
                        .param("entrepriseId", modele.getEntreprise().getId().toString()))
                .andExpect(redirectedUrl("/admin/stages"));
        mvc.perform(get("/api/etudiant/stages").with(user(compte("mehdi.zouari@milestone.test"))))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].etapes", hasSize(5)));
    }

    @Test
    void lEnseignantNeVoitQueSesStages() throws Exception {
        Long id = stageDe(YASMINE).getId();
        mvc.perform(get("/api/enseignant/stages").with(user(compte(SAMI)))).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].etudiant", hasItem("Yasmine Gharbi")));
        mvc.perform(get("/api/enseignant/stages/{id}", id).with(user(compte(INES))))
                .andExpect(status().isNotFound());
    }

    @Test
    void soumissionPuisValidationDUneEtape() throws Exception {
        Etape courante = stageDe(YASMINE).getEtapeCourante().orElseThrow();
        poster(YASMINE, "/api/etudiant/etapes/" + courante.getId() + "/soumission", "{\"message\":\"Terminé\"}", 200);
        poster(INES, "/api/enseignant/etapes/" + courante.getId() + "/validation", "{}", 404);
        poster(SAMI, "/api/enseignant/etapes/" + courante.getId() + "/renvoi", "{\"motif\":\"\"}", 400);
        poster(SAMI, "/api/enseignant/etapes/" + courante.getId() + "/validation", "{}", 200);
        poster(SAMI, "/api/enseignant/etapes/" + courante.getId() + "/validation", "{}", 409);
        org.assertj.core.api.Assertions.assertThat(courante.getStatut()).isEqualTo(StatutEtape.VALIDEE);
    }

    @Test
    void refuseUnLienNonHttp() throws Exception {
        Long id = stageDe(YASMINE).getId();
        mvc.perform(post("/api/etudiant/stages/{id}/livrables", id).with(user(compte(YASMINE))).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Rapport\",\"url\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.url").exists());
        poster(YASMINE, "/api/etudiant/stages/" + id + "/livrables", "{\"titre\":\"Rapport\"}", 400);
        poster(YASMINE, "/api/etudiant/stages/" + id + "/livrables",
                "{\"titre\":\"Rapport\",\"url\":\"https://example.com/r.pdf\"}", 201);
    }

    @Test
    void enregistreAvancementObservationEtReunion() throws Exception {
        Long id = stageDe(YASMINE).getId();
        poster(YASMINE, "/api/etudiant/stages/" + id + "/avancements", "{\"pourcentage\":101,\"travaux\":\"x\"}", 400);
        poster(YASMINE, "/api/etudiant/stages/" + id + "/avancements", "{\"pourcentage\":60,\"travaux\":\"x\"}", 201);
        poster(SAMI, "/api/enseignant/stages/" + id + "/observations",
                "{\"type\":\"RECOMMANDATION\",\"contenu\":\"Relire\"}", 201);
        poster(SAMI, "/api/enseignant/stages/" + id + "/reunions",
                "{\"dateHeure\":\"2027-02-01T10:00\",\"lieu\":\"B12\",\"ordreDuJour\":\"Point\"}", 201);
        mvc.perform(get("/api/etudiant/stages/{id}", id).with(user(compte(YASMINE))))
                .andExpect(jsonPath("$.progression").value(60))
                .andExpect(jsonPath("$.observations[0].contenu").value("Relire"))
                .andExpect(jsonPath("$.reunions", hasSize(3)));
    }

    private void poster(String email, String url, String json, int statut) throws Exception {
        mvc.perform(post(url).with(user(compte(email))).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().is(statut));
    }

    private UserDetails compte(String email) {
        return comptes.loadUserByUsername(email);
    }

    private Stage stageDe(String email) {
        return stages.findTous().stream().filter(s -> s.getEtudiant().getEmail().equals(email)).findFirst().orElseThrow();
    }
}
