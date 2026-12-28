package tn.iit.milestone.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.milestone.domain.Administrateur;
import tn.iit.milestone.domain.Enseignant;
import tn.iit.milestone.domain.Entreprise;
import tn.iit.milestone.domain.Etudiant;
import tn.iit.milestone.domain.Stage;
import tn.iit.milestone.domain.StatutReunion;
import tn.iit.milestone.domain.TypeObservation;
import tn.iit.milestone.repository.AdministrateurRepository;
import tn.iit.milestone.repository.EnseignantRepository;
import tn.iit.milestone.repository.EntrepriseRepository;
import tn.iit.milestone.repository.EtudiantRepository;
import tn.iit.milestone.repository.StageRepository;
import tn.iit.milestone.repository.UtilisateurRepository;

/** Jeu de données fictif du profil « demo ». Ne s'exécute que sur une base vide. */
@Component
@Profile("demo")
@Order(1)
class DonneesDemo implements ApplicationRunner {

    static final String MOT_DE_PASSE = "milestone-demo";

    private final UtilisateurRepository utilisateurs;
    private final AdministrateurRepository administrateurs;
    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    private final PlanSuiviProperties planSuivi;
    private final PasswordEncoder encodeur;

    DonneesDemo(UtilisateurRepository utilisateurs, AdministrateurRepository administrateurs,
                EnseignantRepository enseignants, EtudiantRepository etudiants, EntrepriseRepository entreprises,
                StageRepository stages, PlanSuiviProperties planSuivi, PasswordEncoder encodeur) {
        this.utilisateurs = utilisateurs;
        this.administrateurs = administrateurs;
        this.enseignants = enseignants;
        this.etudiants = etudiants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.planSuivi = planSuivi;
        this.encodeur = encodeur;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (utilisateurs.count() > 0) {
            return;
        }
        String mdp = encodeur.encode(MOT_DE_PASSE);
        administrateurs.save(new Administrateur("Mansour", "Leila", "admin@milestone.test", mdp));

        Enseignant sami = enseignants.save(new Enseignant("Trabelsi", "Sami", "enseignant@milestone.test", mdp,
                "Génie logiciel", "Architectures distribuées"));
        Enseignant ines = enseignants.save(new Enseignant("Chaabane", "Ines", "ines.chaabane@milestone.test", mdp,
                "Science des données", "Apprentissage automatique"));
        enseignants.save(new Enseignant("Ferjani", "Hatem", "hatem.ferjani@milestone.test", mdp,
                "Réseaux et sécurité", null));

        Entreprise nadhour = entreprise("Nadhour Systems", "Édition de logiciels", "Sfax", "Rim Ayadi");
        Entreprise oliva = entreprise("Oliva Data", "Analyse de données", "Tunis", "Karim Jlassi");
        Entreprise medina = entreprise("Medina Mobile", "Applications mobiles", "Sousse", "Nour Khelifi");
        Entreprise cap = entreprise("Cap Industrie", "Maintenance industrielle", "Bizerte", "Walid Sassi");

        Etudiant yasmine = etudiant("Gharbi", "Yasmine", "etudiant@milestone.test", mdp, "GL-2401", "Génie logiciel");
        Etudiant omar = etudiant("Mejri", "Omar", "omar.mejri@milestone.test", mdp, "GL-2402", "Génie logiciel");
        Etudiant salma = etudiant("Bouaziz", "Salma", "salma.bouaziz@milestone.test", mdp, "DS-2403",
                "Science des données");
        Etudiant amine = etudiant("Rekik", "Amine", "amine.rekik@milestone.test", mdp, "RS-2404",
                "Réseaux et sécurité");
        Etudiant farah = etudiant("Ben Salah", "Farah", "farah.bensalah@milestone.test", mdp, "GL-2405",
                "Génie logiciel");
        etudiant("Zouari", "Mehdi", "mehdi.zouari@milestone.test", mdp, "DS-2406", "Science des données");

        LocalDateTime maintenant = LocalDateTime.now().withHour(10).withMinute(0).withSecond(0).withNano(0);

        Stage portail = stage("Portail de suivi des interventions",
                "Concevoir et développer un portail web permettant aux techniciens de suivre leurs interventions.",
                -70, 50, yasmine, nadhour, sami);
        valider(portail, 0, maintenant.minusDays(60), "Sujet clair, planning réaliste.");
        valider(portail, 1, maintenant.minusDays(32), "Bon découpage en couches.");
        portail.declarerAvancement(20, "Entretiens avec trois techniciens et rédaction du cahier des charges.", null,
                maintenant.minusDays(58));
        portail.declarerAvancement(40, "Diagrammes de classes et maquettes validés par l'entreprise.", null,
                maintenant.minusDays(30));
        portail.declarerAvancement(55, "API des interventions terminée, début de l'interface.",
                "Accès tardif à l'environnement de test de l'entreprise.", maintenant.minusDays(6));
        portail.ajouterObservation(TypeObservation.OBSERVATION,
                "La modélisation est solide. Les responsabilités de chaque couche sont bien séparées.",
                maintenant.minusDays(31));
        portail.ajouterObservation(TypeObservation.RECOMMANDATION,
                "Écrivez les tests des services avant d'avancer sur l'interface.", maintenant.minusDays(5));
        portail.planifierReunion(maintenant.minusDays(33), "Salle B12", "Revue de la conception")
                .modifier(maintenant.minusDays(33), "Salle B12", "Revue de la conception", StatutReunion.TENUE,
                        "Conception acceptée. Prochaine étape : développer l'API.");
        portail.planifierReunion(maintenant.plusDays(5), "Salle B12", "Démonstration de l'API");
        portail.deposerLivrable("Cahier des charges", "https://example.com/cahier-des-charges.pdf",
                "Version validée par l'entreprise.", maintenant.minusDays(57));
        portail.deposerLivrable("Dossier de conception", "https://example.com/conception.pdf", null,
                maintenant.minusDays(33));

        Stage mobile = stage("Application mobile de réservation",
                "Développer une application de réservation de terrains de sport.", -45, 60, omar, medina, sami);
        valider(mobile, 0, maintenant.minusDays(36), null);
        mobile.getEtapes().get(1).soumettre("Dossier de conception complet, prêt pour relecture.",
                maintenant.minusDays(2));
        mobile.declarerAvancement(35, "Conception terminée, premiers écrans en cours.", null, maintenant.minusDays(2));

        Stage prevision = stage("Prévision de la demande énergétique",
                "Construire et comparer plusieurs modèles de prévision.", -80, 20, salma, oliva, ines);
        for (int i = 0; i < 3; i++) {
            valider(prevision, i, maintenant.minusDays(70 - 25L * i), null);
        }
        prevision.getEtapes().get(3).soumettre("Première version du rapport.", maintenant.minusDays(8));
        prevision.getEtapes().get(3).renvoyer("La partie évaluation des modèles doit être détaillée.",
                maintenant.minusDays(4));
        prevision.declarerAvancement(80, "Modèles entraînés et comparés, rapport en cours de reprise.", null,
                maintenant.minusDays(3));

        stage("Supervision d'un parc de machines", "Mettre en place des alertes de maintenance préventive.",
                -10, 100, amine, cap, null);

        Stage termine = stage("Refonte du site d'inscription", null, -200, -40, farah, nadhour, ines);
        for (int i = 0; i < 5; i++) {
            valider(termine, i, maintenant.minusDays(180 - 30L * i), null);
        }
    }

    private Entreprise entreprise(String nom, String secteur, String ville, String contact) {
        Entreprise entreprise = new Entreprise(nom, secteur, ville);
        entreprise.modifierContact(contact, "contact@" + nom.toLowerCase().replace(' ', '-') + ".test", null);
        return entreprises.save(entreprise);
    }

    private Etudiant etudiant(String nom, String prenom, String email, String mdp, String matricule, String filiere) {
        return etudiants.save(new Etudiant(nom, prenom, email, mdp, matricule, filiere, "3e année"));
    }

    private Stage stage(String sujet, String description, int debut, int fin, Etudiant etudiant,
                        Entreprise entreprise, Enseignant encadrant) {
        LocalDate jour = LocalDate.now();
        Stage stage = new Stage(sujet, description, jour.plusDays(debut), jour.plusDays(fin), etudiant, entreprise);
        List<PlanSuiviProperties.EtapeModele> modeles = planSuivi.etapes();
        modeles.forEach(m -> stage.ajouterEtape(m.libelle(), m.description()));
        stage.affecterEncadrant(encadrant);
        return stages.save(stage);
    }

    private static void valider(Stage stage, int index, LocalDateTime date, String commentaire) {
        stage.getEtapes().get(index).soumettre(null, date.minusDays(2));
        stage.getEtapes().get(index).valider(commentaire, date);
    }
}
