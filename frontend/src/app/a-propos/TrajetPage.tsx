"use client";

import { useState, type CSSProperties } from "react";
import { Borne } from "@/components/Borne";
import { Glissement } from "@/components/Glissement";
import { Segments } from "@/components/Segments";

const TRAJETS = {
  ssr: {
    titre: "Administration : le serveur écrit la page (SSR)",
    arrets: [
      ["Navigateur", "Demande la page /admin/stages."],
      ["Nginx", "Transmet la demande à Spring Boot."],
      ["Contrôleur MVC", "Vérifie le rôle, puis appelle le service."],
      ["PostgreSQL", "Renvoie les stages par Spring Data JPA."],
      ["Thymeleaf", "Écrit le HTML complet, prêt à afficher."],
    ],
  },
  csr: {
    titre: "Enseignant et étudiant : le navigateur construit la page (CSR)",
    arrets: [
      ["Navigateur", "Ouvre la page /espace/etudiant."],
      ["Nginx", "Envoie la page Next.js, encore sans données."],
      ["API REST", "Reçoit l’appel à /api/etudiant/stages."],
      ["PostgreSQL", "Renvoie les stages, convertis en JSON."],
      ["React", "Affiche le stage, puis le met à jour sans recharger."],
    ],
  },
} as const;

type Mode = keyof typeof TRAJETS;

export function TrajetPage() {
  const [mode, setMode] = useState<Mode>("ssr");
  const { titre, arrets } = TRAJETS[mode];
  return (
    <div className="trajet">
      <Segments<Mode>
        legende="Espace"
        nom="trajet"
        valeur={mode}
        onChoix={setMode}
        options={[
          { valeur: "ssr", libelle: "Administration" },
          { valeur: "csr", libelle: "Enseignant et étudiant" },
        ]}
      />
      <Glissement cle={mode} rang={mode === "ssr" ? 0 : 1}>
        <h3>{titre}</h3>
        <ol className="route" style={{ "--etapes": arrets.length } as CSSProperties}>
          {arrets.map(([nom, role], i) => (
            <li key={nom}>
              <Borne etat={i === 0 ? "VALIDEE" : "COURANTE"} numero={i + 1} />
              <span className="route__trace" />
              <strong>{nom}</strong>
              <small>{role}</small>
            </li>
          ))}
        </ol>
      </Glissement>
    </div>
  );
}
