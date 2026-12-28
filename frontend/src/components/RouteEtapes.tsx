"use client";

import { useState, type CSSProperties, type ReactNode } from "react";
import { Borne, etatBorne, libelleEtat } from "@/components/Borne";
import { Glissement } from "@/components/Glissement";
import { formaterJour } from "@/lib/dates";
import type { Etape, StageDetail } from "@/lib/types";

interface RouteEtapesProps {
  stage: StageDetail;
  /** Actions disponibles sur l'étape choisie, selon le rôle. */
  action: (etape: Etape) => ReactNode;
}

/** Le stage dessiné comme une route : une borne par étape, le détail de la borne choisie en dessous. */
export function RouteEtapes({ stage, action }: RouteEtapesProps) {
  const [choix, setChoix] = useState<number>();
  const courante = stage.etapes.find((e) => e.courante) ?? stage.etapes.at(-1);
  const etape = stage.etapes.find((e) => e.id === choix) ?? courante;
  if (!etape) return null;

  return (
    <section className="zone" aria-labelledby="titre-etapes">
      <h2 id="titre-etapes">
        {stage.statut === "TERMINE" ? "Stage terminé" : stage.statut === "ANNULE" ? "Stage annulé" : "Étapes du stage"}
      </h2>
      <ol className="route" style={{ "--etapes": stage.etapes.length } as CSSProperties}>
        {stage.etapes.map((e) => (
          <li key={e.id}>
            <button
              type="button"
              className="route__etape"
              aria-pressed={e.id === etape.id}
              onClick={() => setChoix(e.id)}
            >
              <Borne etat={etatBorne(e)} numero={e.ordre} />
              <span className="route__trace" />
              <strong>{e.libelle}</strong>
              <small>{libelleEtat(e)}</small>
            </button>
          </li>
        ))}
      </ol>
      <Glissement cle={etape.id} rang={etape.ordre} className="etape-detail">
        <div>
          <h3>{etape.libelle}</h3>
          {etape.description && <p>{etape.description}</p>}
          <dl className="fiche">
            {etape.soumiseLe && (
              <div>
                <dt>Soumise par l’étudiant le {formaterJour(etape.soumiseLe)}</dt>
                <dd>{etape.messageEtudiant ?? "Sans message"}</dd>
              </div>
            )}
            {etape.traiteeLe && (
              <div>
                <dt>
                  Retour de l’encadrant le {formaterJour(etape.traiteeLe)}
                </dt>
                <dd>{etape.commentaireEncadrant ?? "Sans commentaire"}</dd>
              </div>
            )}
          </dl>
        </div>
        <div>{action(etape)}</div>
      </Glissement>
    </section>
  );
}
