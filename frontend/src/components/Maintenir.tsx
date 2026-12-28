"use client";

import { useEffect, useRef } from "react";
import { maintenir } from "@/lib/partage/interactions";

interface MaintenirProps {
  libelle: string;
  /** Posée dans une fenêtre quand le maintien n'est pas possible (lecteur d'écran, commande vocale). */
  question: string;
  onConfirme: () => void;
}

/** Bouton d'action irréversible : il faut le maintenir appuyé pour confirmer. */
export function Maintenir({ libelle, question, onConfirme }: MaintenirProps) {
  const ref = useRef<HTMLButtonElement>(null);
  const action = useRef(onConfirme);
  useEffect(() => {
    action.current = onConfirme;
  });
  useEffect(() => maintenir(ref.current!, () => action.current(), question), [question]);
  return (
    <button ref={ref} type="button" className="maintenir">
      {libelle}
    </button>
  );
}
