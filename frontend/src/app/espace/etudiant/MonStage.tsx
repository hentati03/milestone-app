"use client";

import { useState } from "react";
import { EnteteStage } from "@/components/EnteteStage";
import { Alerte } from "@/components/Espace";
import { Champ, Formulaire } from "@/components/Formulaire";
import { Maintenir } from "@/components/Maintenir";
import ElasticSlider from "@/components/reactbits/ElasticSlider";
import { Releve, SqueletteStage } from "@/components/Releve";
import { RouteEtapes } from "@/components/RouteEtapes";
import { LigneAvancement, LigneLivrable, LigneObservation, LigneReunion, Section } from "@/components/Sections";
import { api, messageErreur } from "@/lib/api";
import type { Etape, StageDetail, StageResume } from "@/lib/types";
import { useRessource } from "@/lib/useRessource";

export function MonStage() {
  const { donnees: stages, erreur } = useRessource<StageResume[]>("/api/etudiant/stages");
  const [choix, setChoix] = useState<number>();
  const id = choix ?? (stages?.find((s) => s.statut === "EN_COURS") ?? stages?.[0])?.id;
  const suivi = useRessource<StageDetail>(id === undefined ? null : `/api/etudiant/stages/${id}`);

  if (erreur ?? suivi.erreur) return <Alerte>{erreur ?? suivi.erreur}</Alerte>;
  if (stages && id === undefined) {
    return (
      <section className="zone">
        <h1>Votre stage n’est pas encore enregistré</h1>
        <p className="vide">
          L’administration pédagogique doit d’abord créer votre stage. Transmettez-lui le sujet, l’entreprise et les
          dates.
        </p>
      </section>
    );
  }
  return (
    <>
      {stages && stages.length > 1 && (
        <div className="champ choix-stage">
          <label htmlFor="stage">Stage affiché</label>
          <select id="stage" value={id} onChange={(e) => setChoix(Number(e.target.value))}>
            {stages.map((s) => (
              <option key={s.id} value={s.id}>
                {s.sujet}
              </option>
            ))}
          </select>
        </div>
      )}
      <Releve squelette={<SqueletteStage />}>
        {suivi.donnees && <Suivi key={id} stage={suivi.donnees} remplacer={suivi.remplacer} />}
      </Releve>
    </>
  );
}

function Suivi({ stage, remplacer }: { stage: StageDetail; remplacer: (stage: StageDetail) => void }) {
  const [echec, setEchec] = useState<string>();
  const { id } = stage;
  const ouvert = stage.statut === "EN_COURS";

  async function ecrire(url: string, methode: "POST" | "DELETE", corps?: unknown) {
    remplacer(await api<StageDetail>(`/api/etudiant${url}`, methode, corps));
  }

  function retirer(livrableId: number) {
    setEchec(undefined);
    ecrire(`/livrables/${livrableId}`, "DELETE").catch((e) => setEchec(messageErreur(e)));
  }

  return (
    <>
      <EnteteStage stage={stage} pour="ETUDIANT" />
      {echec && <Alerte>{echec}</Alerte>}
      <RouteEtapes
        stage={stage}
        action={(etape) => (
          <SoumettreEtape
            etape={etape}
            onEnvoi={(message) => ecrire(`/etapes/${etape.id}/soumission`, "POST", { message })}
          />
        )}
      />
      <div className="colonnes">
        <Section
          titre="Avancement"
          vide="Déclarez un premier avancement pour tenir votre encadrant informé."
          nombre={stage.avancements.length}
          formulaire={
            ouvert && (
              <DeclarerAvancement
                depart={stage.progression}
                onEnvoi={(corps) => ecrire(`/stages/${id}/avancements`, "POST", corps)}
              />
            )
          }
        >
          {stage.avancements.map((a) => (
            <LigneAvancement key={a.id} avancement={a} />
          ))}
        </Section>

        <div className="pile">
          <Section
            titre="Observations de l’encadrant"
            vide="Les observations de votre encadrant apparaîtront ici."
            nombre={stage.observations.length}
          >
            {stage.observations.map((o) => (
              <LigneObservation key={o.id} observation={o} />
            ))}
          </Section>
          <Section titre="Réunions" vide="Aucune réunion n’est prévue." nombre={stage.reunions.length}>
            {stage.reunions.map((r) => (
              <LigneReunion key={r.id} reunion={r} />
            ))}
          </Section>
        </div>

        <Section
          titre="Livrables"
          vide="Ajoutez le lien vers votre premier livrable."
          nombre={stage.livrables.length}
          formulaire={
            ouvert && (
              <Formulaire
                bouton="Déposer le livrable"
                succes="Livrable déposé."
                discret
                onEnvoi={(saisie) => ecrire(`/stages/${id}/livrables`, "POST", saisie)}
              >
                {(erreurs) => (
                  <>
                    <Champ nom="titre" libelle="Titre" erreurs={erreurs} max={160} />
                    <Champ nom="url" libelle="Lien" type="url" aide="https://" erreurs={erreurs} max={500} />
                    <Champ nom="description" libelle="Description (facultatif)" erreurs={erreurs} max={1000} />
                  </>
                )}
              </Formulaire>
            )
          }
        >
          {stage.livrables.map((l) => (
            <LigneLivrable
              key={l.id}
              livrable={l}
              action={
                ouvert && (
                  <Maintenir
                    libelle="Maintenir pour retirer"
                    question={`Retirer le livrable « ${l.titre} » ?`}
                    onConfirme={() => retirer(l.id)}
                  />
                )
              }
            />
          ))}
        </Section>
      </div>
    </>
  );
}

function SoumettreEtape({ etape, onEnvoi }: { etape: Etape; onEnvoi: (message: string) => Promise<void> }) {
  if (etape.statut === "SOUMISE") return <p className="vide">Votre encadrant doit maintenant relire cette étape.</p>;
  if (etape.statut === "VALIDEE") return null;
  if (!etape.courante) return <p className="vide">Cette étape s’ouvrira quand la précédente sera validée.</p>;
  return (
    <Formulaire
      bouton="Soumettre l’étape"
      succes="Étape soumise."
      onEnvoi={(saisie) => onEnvoi(saisie.message)}
    >
      {(erreurs) => (
        <Champ
          nom="message"
          libelle={etape.statut === "A_REPRENDRE" ? "Ce que vous avez corrigé" : "Message à l’encadrant (facultatif)"}
          type="zone"
          erreurs={erreurs}
          max={1000}
        />
      )}
    </Formulaire>
  );
}

interface DeclarerAvancementProps {
  depart: number;
  onEnvoi: (corps: { pourcentage: number; travaux: string; difficultes: string }) => Promise<void>;
}

function DeclarerAvancement({ depart, onEnvoi }: DeclarerAvancementProps) {
  const [pourcentage, setPourcentage] = useState(depart);
  return (
    <Formulaire
      bouton="Déclarer l’avancement"
      succes="Avancement déclaré."
      discret
      onEnvoi={({ travaux, difficultes }) => onEnvoi({ pourcentage, travaux, difficultes })}
    >
      {(erreurs) => (
        <>
          <div className="champ">
            <span className="curseur__titre">
              Avancement global <strong>{pourcentage} %</strong>
            </span>
            <ElasticSlider
              className="curseur"
              value={pourcentage}
              onChange={(v) => setPourcentage(Math.round(v))}
              maxValue={100}
              isStepped
              stepSize={5}
              leftIcon={null}
              rightIcon={null}
              valuePosition="none"
              thumb
              rangeColor="#f5b81c"
              trackColor="#d5dbd9"
              thumbColor="#16283a"
              restOpacity={1}
              wheel={false}
              ariaLabel="Avancement global en pourcentage"
            />
          </div>
          <Champ nom="travaux" libelle="Travaux réalisés" type="zone" erreurs={erreurs} max={2000} />
          <Champ nom="difficultes" libelle="Difficultés (facultatif)" erreurs={erreurs} max={2000} />
        </>
      )}
    </Formulaire>
  );
}
