"use client";

import { useEffect, useId, useRef, useState, type FormEvent, type ReactNode } from "react";
import { ErreurApi, messageErreur } from "@/lib/api";

export type Saisie = Record<string, string>;

interface FormulaireProps {
  bouton: string;
  /** Message affiché après l'envoi. */
  succes: string;
  discret?: boolean;
  onEnvoi: (saisie: Saisie) => Promise<void>;
  children: (erreurs: Record<string, string>) => ReactNode;
}

/** Envoi sans rechargement : ignore le double clic, montre la progression dans le bouton, affiche les erreurs de l'API sous chaque champ. */
export function Formulaire({ bouton, succes, discret, onEnvoi, children }: FormulaireProps) {
  const ref = useRef<HTMLFormElement>(null);
  const occupe = useRef(false);
  const [etat, setEtat] = useState<"envoi" | "fait">();
  const [erreurs, setErreurs] = useState<Record<string, string>>({});
  const [message, setMessage] = useState<{ texte: string; echec: boolean }>();

  // La coche laisse ensuite la place au libellé du bouton.
  useEffect(() => {
    if (etat !== "fait") return;
    const t = setTimeout(() => setEtat(undefined), 1400);
    return () => clearTimeout(t);
  }, [etat]);

  async function envoyer(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (occupe.current) return;
    occupe.current = true;
    const saisie = Object.fromEntries(new FormData(e.currentTarget)) as Saisie;
    setEtat("envoi");
    setMessage(undefined);
    try {
      await onEnvoi(saisie);
      ref.current?.reset();
      setErreurs({});
      setMessage({ texte: succes, echec: false });
      setEtat("fait");
    } catch (erreur) {
      const champs = erreur instanceof ErreurApi ? erreur.erreurs : {};
      setErreurs(champs);
      setMessage({ texte: messageErreur(erreur), echec: true });
      setEtat(undefined);
    } finally {
      occupe.current = false;
    }
  }

  return (
    <form ref={ref} className="formulaire" onSubmit={envoyer} noValidate>
      {children(erreurs)}
      <div className="actions">
        <button className={discret ? "bouton bouton--discret" : "bouton"} data-etat={etat}>
          {bouton}
        </button>
        {etat === "envoi" && <span className="hors-ecran" role="progressbar" aria-label="Envoi en cours" />}
        <span role="status" className={message?.echec ? "faute" : "reussite"}>
          {message?.texte}
        </span>
      </div>
    </form>
  );
}

interface ChampProps {
  nom: string;
  libelle: string;
  erreurs: Record<string, string>;
  type?: "text" | "url" | "datetime-local" | "zone";
  aide?: string;
  valeur?: string;
  max?: number;
}

export function Champ({ nom, libelle, erreurs, type = "text", aide, valeur, max }: ChampProps) {
  const id = useId();
  const erreur = erreurs[nom];
  const commun = {
    id,
    name: nom,
    defaultValue: valeur,
    maxLength: max,
    placeholder: aide,
    className: erreur ? "invalide" : undefined,
    "aria-invalid": erreur ? true : undefined,
    "aria-describedby": erreur ? `${id}-faute` : undefined,
  };
  return (
    <div className="champ">
      <label htmlFor={id}>{libelle}</label>
      {type === "zone" ? <textarea {...commun} /> : <input type={type} {...commun} />}
      {erreur && (
        <p className="faute" id={`${id}-faute`}>
          {erreur}
        </p>
      )}
    </div>
  );
}
