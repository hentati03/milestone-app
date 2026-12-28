import { NavSite } from "@/components/Nav";
import { EtapesDuStage } from "./EtapesDuStage";
import "./accueil.css";

export default function Accueil() {
  return (
    <>
      <NavSite page="accueil" />
      <section className="hero">
        <div className="scene">
          {/* eslint-disable @next/next/no-img-element -- la photo et sa découpe doivent garder exactement le même cadrage */}
          <img
            className="layer"
            src="/hero.webp"
            alt="Bâtiment aux hauts murs de brique rouge sous un ciel dégagé"
            fetchPriority="high"
          />
          <h1 className="name">Milestone</h1>
          <img className="layer" src="/hero-cutout.webp" alt="" />
          {/* eslint-enable @next/next/no-img-element */}
        </div>
        <aside className="hero__carte">
          <strong>5 étapes, 1 encadrant</strong>
          <p>Vous soumettez chaque étape. Votre encadrant la valide ou vous dit quoi reprendre.</p>
        </aside>
      </section>

      <main className="accueil">
        <section id="etapes">
          <h2>Un stage, cinq bornes</h2>
          <p>L’étape suivante s’ouvre dès que la précédente est validée. Touchez une borne pour voir qui fait quoi.</p>
          <EtapesDuStage />
        </section>
        <section id="espaces">
          <h2>À chacun son espace</h2>
          <dl className="espaces">
            <div>
              <dt>Étudiant</dt>
              <dd>Déclare son avancement, dépose ses livrables et lit les observations de son encadrant.</dd>
            </div>
            <div>
              <dt>Enseignant encadrant</dt>
              <dd>Suit ses étudiants, planifie les réunions et valide les étapes.</dd>
            </div>
            <div>
              <dt>Administration pédagogique</dt>
              <dd>Gère les comptes et les entreprises, affecte les encadrants et consulte les statistiques.</dd>
            </div>
          </dl>
        </section>
      </main>
      <footer className="pied">
        
      </footer>
    </>
  );
}
