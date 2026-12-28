"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useState, type ReactNode } from "react";
import { EnteteStage } from "@/components/EnteteStage";
import { Alerte } from "@/components/Espace";
import { Champ, Formulaire, type Saisie } from "@/components/Formulaire";
import { Maintenir } from "@/components/Maintenir";
import { Releve, SqueletteStage } from "@/components/Releve";
import { RouteEtapes } from "@/components/RouteEtapes";
import { Segments } from "@/components/Segments";
import { Ligne, LigneAvancement, LigneLivrable, LigneObservation, LigneReunion, Section } from "@/components/Sections";
import { api, messageErreur } from "@/lib/api";
import type { Etape, Reunion, StageDetail } from "@/lib/types";
import { useRessource } from "@/lib/useRessource";

type Ecrire = (url: string, methode: "POST" | "PUT" | "DELETE", corps?: unknown) => Promise<void>;

export function SuiviStage() {
  const id = useSearchParams().get("id");
  const valide = id !== null && /^\d+$/.test(id);
  const { donnees: stage, erreur, remplacer } = useRessource<StageDetail>(
    valide ? `/api/enseignant/stages/${id}` : null,
  );

  const retour = <Link href="/espace/enseignant">Revenir à mes étudiants</Link>;
  if (!valide) return <Alerte>Ce lien est incomplet. {retour}</Alerte>;
  if (erreur) {
    return (
      <Alerte>
        {erreur} {retour}
      </Alerte>
    );
  }
  return (
    <Releve squelette={<SqueletteStage />}>
      {stage && <Suivi key={id} stage={stage} remplacer={remplacer} retour={retour} />}
    </Releve>
  );
}

interface SuiviProps {
  stage: StageDetail;
  remplacer: (stage: StageDetail) => void;
  retour: ReactNode;
}

function Suivi({ stage, remplacer, retour }: SuiviProps) {
  const [echec, setEchec] = useState<string>();
  const [modifiee, setModifiee] = useState<number>();
  const { id } = stage;
  const ouvert = stage.statut === "EN_COURS";
  const ecrire: Ecrire = async (url, methode, corps) =>
    remplacer(await api<StageDetail>(`/api/enseignant${url}`, methode, corps));

  function supprimer(r: Reunion) {
    setEchec(undefined);
    ecrire(`/reunions/${r.id}`, "DELETE").catch((e) => setEchec(messageErreur(e)));
  }

  return (
    <>
      <nav aria-label="Retour">{retour}</nav>
      <EnteteStage stage={stage} pour="ENSEIGNANT" />
      {echec && <Alerte>{echec}</Alerte>}
      <RouteEtapes stage={stage} action={(etape) => <TraiterEtape etape={etape} ecrire={ecrire} />} />
      <div className="colonnes">
        <Section
          titre="Observations et recommandations"
          vide="Vos observations seront visibles par l’étudiant."
          nombre={stage.observations.length}
          formulaire={
            ouvert && (
              <Formulaire
                bouton="Ajouter"
                succes="Ajouté au suivi."
                discret
                onEnvoi={(saisie) => ecrire(`/stages/${id}/observations`, "POST", saisie)}
              >
                {(erreurs) => (
                  <>
                    <Segments
                      legende="Type"
                      nom="type"
                      options={[
                        { valeur: "OBSERVATION", libelle: "Observation" },
                        { valeur: "RECOMMANDATION", libelle: "Recommandation" },
                      ]}
                    />
                    <Champ nom="contenu" libelle="Contenu" type="zone" erreurs={erreurs} max={2000} />
                  </>
                )}
              </Formulaire>
            )
          }
        >
          {stage.observations.map((o) => (
            <LigneObservation key={o.id} observation={o} />
          ))}
        </Section>

        <Section
          titre="Réunions de suivi"
          vide="Planifiez une première réunion."
          nombre={stage.reunions.length}
          formulaire={
            ouvert && (
              <Formulaire
                bouton="Planifier la réunion"
                succes="Réunion planifiée."
                discret
                onEnvoi={(saisie) => ecrire(`/stages/${id}/reunions`, "POST", corpsReunion(saisie))}
              >
                {(erreurs) => <ChampsReunion erreurs={erreurs} />}
              </Formulaire>
            )
          }
        >
          {stage.reunions.map((r) =>
            r.id === modifiee ? (
              <Ligne key={r.id}>
                <Formulaire
                  bouton="Enregistrer la réunion"
                  succes="Réunion enregistrée."
                  discret
                  onEnvoi={async (saisie) => {
                    await ecrire(`/reunions/${r.id}`, "PUT", corpsReunion(saisie));
                    setModifiee(undefined);
                  }}
                >
                  {(erreurs) => (
                    <>
                      <ChampsReunion erreurs={erreurs} reunion={r} />
                      <div className="champ">
                        <label htmlFor={`statut-${r.id}`}>Statut</label>
                        <select id={`statut-${r.id}`} name="statut" defaultValue={r.statut}>
                          <option value="PLANIFIEE">Prévue</option>
                          <option value="TENUE">Tenue</option>
                          <option value="ANNULEE">Annulée</option>
                        </select>
                      </div>
                      <Champ
                        nom="compteRendu"
                        libelle="Compte rendu (facultatif)"
                        type="zone"
                        erreurs={erreurs}
                        valeur={r.compteRendu ?? ""}
                        max={4000}
                      />
                    </>
                  )}
                </Formulaire>
                <button type="button" className="lien" onClick={() => setModifiee(undefined)}>
                  Fermer sans enregistrer
                </button>
              </Ligne>
            ) : (
              <LigneReunion
                key={r.id}
                reunion={r}
                action={
                  ouvert && (
                    <div className="actions">
                      <button type="button" className="lien" onClick={() => setModifiee(r.id)}>
                        Modifier ou rédiger le compte rendu
                      </button>
                      <Maintenir
                        libelle="Maintenir pour supprimer"
                        question={`Supprimer la réunion « ${r.ordreDuJour} » ?`}
                        onConfirme={() => supprimer(r)}
                      />
                    </div>
                  )
                }
              />
            ),
          )}
        </Section>

        <div className="pile">
          <Section
            titre="Avancements déclarés"
            vide="L’étudiant n’a encore rien déclaré."
            nombre={stage.avancements.length}
          >
            {stage.avancements.map((a) => (
              <LigneAvancement key={a.id} avancement={a} />
            ))}
          </Section>
          <Section titre="Livrables" vide="L’étudiant n’a encore rien déposé." nombre={stage.livrables.length}>
            {stage.livrables.map((l) => (
              <LigneLivrable key={l.id} livrable={l} />
            ))}
          </Section>
        </div>
      </div>
    </>
  );
}

function corpsReunion(saisie: Saisie) {
  return { ...saisie, dateHeure: saisie.dateHeure || null };
}

function ChampsReunion({ erreurs, reunion }: { erreurs: Record<string, string>; reunion?: Reunion }) {
  return (
    <>
      <Champ
        nom="dateHeure"
        libelle="Date et heure"
        type="datetime-local"
        erreurs={erreurs}
        valeur={reunion?.dateHeure.slice(0, 16)}
      />
      <Champ nom="lieu" libelle="Salle ou lien" erreurs={erreurs} valeur={reunion?.lieu} max={200} />
      <Champ nom="ordreDuJour" libelle="Ordre du jour" erreurs={erreurs} valeur={reunion?.ordreDuJour} max={1000} />
    </>
  );
}

function TraiterEtape({ etape, ecrire }: { etape: Etape; ecrire: Ecrire }) {
  const [decision, setDecision] = useState<"validation" | "renvoi">("validation");
  if (etape.statut !== "SOUMISE") {
    return etape.courante ? <p className="vide">L’étudiant n’a pas encore soumis cette étape.</p> : null;
  }
  const valide = decision === "validation";
  return (
    <Formulaire
      bouton={valide ? "Valider l’étape" : "Renvoyer à l’étudiant"}
      succes={valide ? "Étape validée." : "Étape renvoyée."}
      onEnvoi={(saisie) =>
        ecrire(
          `/etapes/${etape.id}/${decision}`,
          "POST",
          valide ? { commentaire: saisie.texte } : { motif: saisie.texte },
        )
      }
    >
      {(erreurs) => (
        <>
          <Segments
            legende="Votre décision"
            nom="decision"
            valeur={decision}
            onChoix={setDecision}
            options={[
              { valeur: "validation", libelle: "Valider" },
              { valeur: "renvoi", libelle: "Demander une reprise" },
            ]}
          />
          <Champ
            nom="texte"
            libelle={valide ? "Commentaire (facultatif)" : "Ce qui doit être repris"}
            type="zone"
            erreurs={{ texte: erreurs.commentaire ?? erreurs.motif }}
            max={1000}
          />
        </>
      )}
    </Formulaire>
  );
}
