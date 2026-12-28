"use client";

import { useEffect, useState } from "react";
import { api, messageErreur } from "./api";

/** Charge une ressource de l'API. `url` à null suspend le chargement. */
export function useRessource<T>(url: string | null) {
  const [etat, setEtat] = useState<{ url: string; donnees?: T; erreur?: string } | null>(null);

  useEffect(() => {
    if (url === null) return;
    let actif = true;
    api<T>(url)
      .then((donnees) => actif && setEtat({ url, donnees }))
      .catch((e) => actif && setEtat({ url, erreur: messageErreur(e) }));
    return () => {
      actif = false;
    };
  }, [url]);

  const courant = etat?.url === url ? etat : null;
  return {
    donnees: courant?.donnees,
    erreur: courant?.erreur,
    remplacer: (donnees: T) => {
      if (url !== null) setEtat({ url, donnees });
    },
  };
}
