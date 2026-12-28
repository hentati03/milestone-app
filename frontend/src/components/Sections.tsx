"use client";

import { AnimatePresence, motion, MotionConfig } from "motion/react";
import type { ReactNode } from "react";
import { formaterJour, formaterJourHeure } from "@/lib/dates";
import type { Avancement, Livrable, Observation, Reunion, StatutReunion } from "@/lib/types";

interface SectionProps {
  titre: string;
  vide: string;
  nombre: number;
  children: ReactNode;
  formulaire?: ReactNode;
}

export function Section({ titre, vide, nombre, children, formulaire }: SectionProps) {
  return (
    <section className="zone">
      <h2>{titre}</h2>
      {formulaire}
      {nombre === 0 && <p className="vide">{vide}</p>}
      <MotionConfig reducedMotion="user">
        <ul className="journal">
          <AnimatePresence initial={false}>{children}</AnimatePresence>
        </ul>
      </MotionConfig>
    </section>
  );
}

/** Une ligne ajoutée apparaît, une ligne retirée s'efface, et les autres glissent vers leur nouvelle place. */
export function Ligne({ className, children }: { className?: string; children: ReactNode }) {
  return (
    <motion.li
      layout="position"
      className={className}
      initial={{ opacity: 0, y: -12 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, transition: { duration: 0.15 } }}
      transition={{ duration: 0.3, ease: [0.2, 0.8, 0.2, 1] }}
    >
      {children}
    </motion.li>
  );
}

export function LigneObservation({ observation: o }: { observation: Observation }) {
  return (
    <Ligne>
      <small>
        {o.type === "RECOMMANDATION" ? "Recommandation" : "Observation"} de {o.auteur}, {formaterJour(o.creeeLe)}
      </small>
      <p>{o.contenu}</p>
    </Ligne>
  );
}

export function LigneAvancement({ avancement: a }: { avancement: Avancement }) {
  return (
    <Ligne className="ligne-avancement">
      <strong>{a.pourcentage} %</strong>
      <div>
        <small>{formaterJour(a.declareLe)}</small>
        <p>{a.travaux}</p>
        {a.difficultes && <p className="difficulte">Difficulté : {a.difficultes}</p>}
      </div>
    </Ligne>
  );
}

export function LigneLivrable({ livrable: l, action }: { livrable: Livrable; action?: ReactNode }) {
  return (
    <Ligne>
      <p>
        {l.url ? (
          <a href={l.url} target="_blank" rel="noopener noreferrer">
            {l.titre}
          </a>
        ) : (
          <strong>{l.titre}</strong>
        )}
      </p>
      {l.description && <p>{l.description}</p>}
      <small>Déposé le {formaterJour(l.deposeLe)}</small> {action}
    </Ligne>
  );
}

const STATUTS: Record<StatutReunion, string> = { PLANIFIEE: "Prévue", TENUE: "Tenue", ANNULEE: "Annulée" };

export function LigneReunion({ reunion: r, action }: { reunion: Reunion; action?: ReactNode }) {
  return (
    <Ligne>
      <small>
        {STATUTS[r.statut]}, {formaterJourHeure(r.dateHeure)}, {r.lieu}
      </small>
      <p>
        <strong>{r.ordreDuJour}</strong>
      </p>
      {r.compteRendu && <p>{r.compteRendu}</p>}
      {action}
    </Ligne>
  );
}
