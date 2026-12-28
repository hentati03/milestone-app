"use client";

import { useState, type ReactNode } from "react";
import { Nav } from "@/components/Nav";
import { messageErreur, seDeconnecter } from "@/lib/api";
import type { Role, Utilisateur } from "@/lib/types";
import { useRessource } from "@/lib/useRessource";

const ACCUEILS: Record<Role, string> = {
  ADMIN: "/admin",
  ENSEIGNANT: "/espace/enseignant",
  ETUDIANT: "/espace/etudiant",
};

/**
 * Cadre des espaces connectés. Vérifie la session avant d'afficher le contenu ;
 * la vraie protection reste côté serveur, sur chaque appel d'API.
 */
export function Espace({ role, children }: { role: Role; children: ReactNode }) {
  const { donnees: moi, erreur } = useRessource<Utilisateur>("/api/moi");
  const [echec, setEchec] = useState<string>();

  return (
    <>
      <Nav
        large
        nom="Espace"
        accueil={ACCUEILS[role]}
        actif={ACCUEILS[role]}
        liens={[{ href: ACCUEILS[role], libelle: role === "ETUDIANT" ? "Mon stage" : "Mes étudiants" }]}
      >
        {moi && (
          <div className="compte">
            <span>{moi.nomComplet}</span>
            <button
              className="deconnexion"
              type="button"
              onClick={() => seDeconnecter().catch((e) => setEchec(messageErreur(e)))}
            >
              Se déconnecter
            </button>
          </div>
        )}
      </Nav>
      <main className="page">
        {(erreur ?? echec) && <Alerte>{erreur ?? echec}</Alerte>}
        {moi && moi.role !== role && (
          <Alerte>
            Cette page est réservée à un autre rôle. <a href={ACCUEILS[moi.role]}>Aller à mon espace</a>
          </Alerte>
        )}
        {moi?.role === role && children}
      </main>
    </>
  );
}

export function Alerte({ children }: { children: ReactNode }) {
  return (
    <p className="message message--erreur" role="alert">
      {children}
    </p>
  );
}
