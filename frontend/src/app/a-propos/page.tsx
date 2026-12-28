import type { Metadata } from "next";
import { NavSite } from "@/components/Nav";
import { TrajetPage } from "./TrajetPage";
import "../accueil.css";
import "./a-propos.css";

export const metadata: Metadata = {
  title: "À propos",
  description: "Ce que fait Milestone, les règles du suivi et le fonctionnement de l’application.",
};

const REGLES = [
  ["Un stage à la fois", "Un étudiant n’a qu’un stage en cours. Le suivant se crée quand le précédent est terminé ou annulé."],
  ["Les étapes dans l’ordre", "Une étape s’ouvre quand la précédente est validée. Impossible d’en sauter une."],
  ["L’encadrant décide", "Il valide l’étape soumise, ou la renvoie en écrivant ce qui doit être repris."],
  ["La soutenance clôt le stage", "Quand la dernière étape est validée, le stage passe en terminé et reste consultable."],
];

const TECHNIQUES = [
  ["Spring Boot 4.2", "Métier, sécurité et API REST"],
  ["Thymeleaf", "Connexion et administration"],
  ["Next.js 16", "Accueil et espaces de suivi"],
  ["PostgreSQL 17", "Données, avec Spring Data JPA"],
  ["Docker Compose", "Trois conteneurs derrière Nginx"],
];

export default function APropos() {
  return (
    <>
      <NavSite page="a-propos" />
      <header className="mur">
        <h1>Tout le suivi d’un stage au même endroit.</h1>
        <p>
          Milestone permet à un établissement de gérer les étudiants en stage, les entreprises d’accueil, les enseignants
          encadrants et les étapes du suivi.
        </p>
      </header>
      <main className="accueil">
        <section>
          <h2>Les règles du suivi</h2>
          <dl className="espaces">
            {REGLES.map(([titre, texte]) => (
              <div key={titre}>
                <dt>{titre}</dt>
                <dd>{texte}</dd>
              </div>
            ))}
          </dl>
        </section>
        <section>
          <h2>Le trajet d’une page</h2>
          <p>Milestone affiche ses pages de deux façons. Changez d’espace pour suivre la demande du clic à l’écran.</p>
          <TrajetPage />
        </section>
        <section className="projet">
          <div>
            <h2>Le projet</h2>
            <p>
              Milestone est un mini-projet du cours « Architectures logicielles évoluées : Framework Spring » de
              l’Institut International Technologie, année universitaire 2026/2027.
            </p>
            <a className="bouton projet__acces" href="/login">
              Ouvrir mon espace
            </a>
          </div>
          <dl className="techniques">
            {TECHNIQUES.map(([nom, role]) => (
              <div key={nom}>
                <dt>{nom}</dt>
                <dd>{role}</dd>
              </div>
            ))}
          </dl>
        </section>
      </main>
    </>
  );
}
