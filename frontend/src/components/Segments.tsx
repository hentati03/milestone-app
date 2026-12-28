"use client";

import { useEffect, useRef } from "react";
import { glisseur } from "@/lib/partage/interactions";

interface SegmentsProps<V extends string> {
  legende: string;
  nom: string;
  options: { valeur: V; libelle: string }[];
  /** Choix contrôlé. Sans lui, la première option est choisie au départ. */
  valeur?: V;
  onChoix?: (valeur: V) => void;
}

/** Choix exclusif : de vrais boutons radio, avec un repère qui glisse vers l'option choisie. */
export function Segments<V extends string>({ legende, nom, options, valeur, onChoix }: SegmentsProps<V>) {
  const ref = useRef<HTMLDivElement>(null);
  useEffect(() => {
    const g = glisseur(ref.current!);
    return () => g.detruire();
  }, []);

  return (
    <fieldset className="choix">
      <legend>{legende}</legend>
      <div ref={ref} className="segments">
        <span className="glisseur" aria-hidden="true" />
        {options.map((o, i) => (
          <label key={o.valeur} data-onglet>
            <input
              type="radio"
              name={nom}
              value={o.valeur}
              {...(onChoix
                ? { checked: o.valeur === valeur, onChange: () => onChoix(o.valeur) }
                : { defaultChecked: i === 0 })}
            />
            {o.libelle}
          </label>
        ))}
      </div>
    </fieldset>
  );
}
