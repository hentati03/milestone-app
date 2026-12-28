import CountUp from "@/components/reactbits/CountUp";
import { formaterJour } from "@/lib/dates";
import type { StageDetail } from "@/lib/types";

/** @param pour rôle du lecteur : l'étudiant voit son encadrant, l'enseignant voit l'étudiant */
export function EnteteStage({ stage, pour }: { stage: StageDetail; pour: "ETUDIANT" | "ENSEIGNANT" }) {
  const personne = pour === "ETUDIANT" ? stage.encadrant : stage.etudiant;
  return (
    <header className="stage-entete">
      <div>
        <h1>{stage.sujet}</h1>
        {stage.description && <p>{stage.description}</p>}
        <dl className="reperes-stage">
          <div>
            <dt>{pour === "ETUDIANT" ? "Encadrant" : "Étudiant"}</dt>
            <dd>
              {personne ? personne.nom : "Pas encore affecté"}
              {personne && <small>{personne.precision}</small>}
              {personne?.email && <a href={`mailto:${personne.email}`}>{personne.email}</a>}
            </dd>
          </div>
          <div>
            <dt>Entreprise</dt>
            <dd>
              {stage.entreprise.nom}
              <small>{stage.entreprise.precision}</small>
            </dd>
          </div>
          <div>
            <dt>Période</dt>
            <dd>
              {formaterJour(stage.dateDebut)}
              <small>au {formaterJour(stage.dateFin)}</small>
            </dd>
          </div>
        </dl>
      </div>
      <p className="avancement-total">
        <strong>
          <CountUp to={stage.progression} duration={0.9} suffix=" %" />
        </strong>
        <span>d’avancement déclaré</span>
      </p>
    </header>
  );
}
