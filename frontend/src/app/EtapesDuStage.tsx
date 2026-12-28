"use client";

import { Borne } from "@/components/Borne";
import Stepper, { Step } from "@/components/reactbits/Stepper";

const ETAPES = [
  {
    titre: "Cadrage du sujet",
    etudiant: "Rédige le sujet, les objectifs et le planning avec l’entreprise.",
    encadrant: "Vérifie que le sujet est clair et tient dans la durée du stage.",
  },
  {
    titre: "Analyse et conception",
    etudiant: "Décrit les besoins et modélise la solution.",
    encadrant: "Relit la conception avant que le développement commence.",
  },
  {
    titre: "Réalisation",
    etudiant: "Construit la solution et déclare son avancement.",
    encadrant: "Suit l’avancement en réunion et ajoute ses recommandations.",
  },
  {
    titre: "Rapport de stage",
    etudiant: "Dépose le lien vers son rapport complet.",
    encadrant: "Valide le rapport ou précise ce qui doit être repris.",
  },
  {
    titre: "Soutenance",
    etudiant: "Présente son travail devant le jury.",
    encadrant: "Valide la dernière étape, ce qui termine le stage.",
  },
];

export function EtapesDuStage() {
  return (
    <Stepper
      className="etapes-accueil"
      initialStep={1}
      linear={false}
      frame={false}
      theme="light"
      width="100%"
      showFooter={false}
      renderStepIndicator={({ step, currentStep, onStepClick }) => (
        <button
          type="button"
          className="etapes-accueil__borne"
          aria-label={`Étape ${step} : ${ETAPES[step - 1].titre}`}
          aria-current={step === currentStep ? "step" : undefined}
          onClick={() => onStepClick(step)}
        >
          <Borne etat={step < currentStep ? "VALIDEE" : step === currentStep ? "COURANTE" : "A_FAIRE"} numero={step} />
        </button>
      )}
    >
      {ETAPES.map((e) => (
        <Step key={e.titre}>
          <h3>{e.titre}</h3>
          <dl className="roles">
            <div>
              <dt>L’étudiant</dt>
              <dd>{e.etudiant}</dd>
            </div>
            <div>
              <dt>L’encadrant</dt>
              <dd>{e.encadrant}</dd>
            </div>
          </dl>
        </Step>
      ))}
    </Stepper>
  );
}
