import type { Etape } from "@/lib/types";

const LIBELLES = {
  A_FAIRE: "À faire",
  COURANTE: "En cours",
  SOUMISE: "En attente de validation",
  A_REPRENDRE: "À reprendre",
  VALIDEE: "Validée",
} as const;

type EtatBorne = keyof typeof LIBELLES;

/** L'étape sur laquelle l'étudiant travaille se distingue des étapes suivantes. */
export function etatBorne(etape: Etape): EtatBorne {
  return etape.courante && etape.statut === "A_FAIRE" ? "COURANTE" : etape.statut;
}

export function libelleEtat(etape: Etape): string {
  return LIBELLES[etatBorne(etape)];
}

export function Borne({ etat, numero }: { etat: EtatBorne; numero: number }) {
  return (
    <span className={`borne borne--${etat}`} aria-hidden="true">
      {numero}
    </span>
  );
}

export function BornesMini({ etapes }: { etapes: Etape[] }) {
  const validees = etapes.filter((e) => e.statut === "VALIDEE").length;
  return (
    <span className="bornes-mini" role="img" aria-label={`${validees} étapes validées sur ${etapes.length}`}>
      {etapes.map((e) => (
        <span key={e.id} className={`borne borne--mini borne--${etatBorne(e)}`} />
      ))}
    </span>
  );
}
