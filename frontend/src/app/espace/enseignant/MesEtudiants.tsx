"use client";

import Link from "next/link";
import { BornesMini, libelleEtat } from "@/components/Borne";
import { Alerte } from "@/components/Espace";
import { Releve, SqueletteListe } from "@/components/Releve";
import type { StageResume } from "@/lib/types";
import { useRessource } from "@/lib/useRessource";

const STATUTS = { EN_COURS: "En cours", TERMINE: "Stage terminé", ANNULE: "Stage annulé" } as const;

const aValider = (s: StageResume) => s.etapes.some((e) => e.statut === "SOUMISE");
const rang = (s: StageResume) => (s.statut !== "EN_COURS" ? 2 : aValider(s) ? 0 : 1);

export function MesEtudiants() {
  const { donnees: stages, erreur } = useRessource<StageResume[]>("/api/enseignant/stages");
  if (erreur) return <Alerte>{erreur}</Alerte>;
  return <Releve squelette={<SqueletteListe />}>{stages && <Liste stages={stages} />}</Releve>;
}

function Liste({ stages }: { stages: StageResume[] }) {
  const attente = stages.filter(aValider).length;
  return (
    <>
      <div className="entete">
        <div>
          <h1>Mes étudiants</h1>
          <p>
            {attente === 0
              ? "Aucune étape n’attend votre validation."
              : attente === 1
                ? "1 étape attend votre validation."
                : `${attente} étapes attendent votre validation.`}
          </p>
        </div>
      </div>
      {stages.length === 0 ? (
        <section className="zone">
          <p className="vide">
            Aucun étudiant ne vous est affecté. L’administration pédagogique s’occupe des affectations.
          </p>
        </section>
      ) : (
        <ul className="etudiants">
          {stages
            .toSorted((a, b) => rang(a) - rang(b))
            .map((s) => {
              const courante = s.etapes.find((e) => e.courante);
              return (
                <li key={s.id} className={aValider(s) ? "etudiant etudiant--attente" : "etudiant"}>
                  <div>
                    <h2>
                      <Link href={`/espace/enseignant/stage?id=${s.id}`}>{s.etudiant}</Link>
                    </h2>
                    <p>
                      {s.sujet}, {s.entreprise}
                    </p>
                  </div>
                  <BornesMini etapes={s.etapes} />
                  <p>
                    {courante ? (
                      <>
                        <strong>{courante.libelle}</strong>
                        <small>{libelleEtat(courante)}</small>
                      </>
                    ) : (
                      <strong>{STATUTS[s.statut]}</strong>
                    )}
                  </p>
                  <p className="etudiant__progression">{s.progression} %</p>
                </li>
              );
            })}
        </ul>
      )}
    </>
  );
}
