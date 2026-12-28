"use client";

import { useEffect, useState, type ReactNode } from "react";

/** Un chargement plus court que ce délai n'affiche pas de squelette. */
const DELAI = 180;
const BALAYAGE = 750;

interface ReleveProps {
  /** Forme de la page pendant le chargement. */
  squelette: ReactNode;
  /** Contenu, vide tant que les données ne sont pas là. */
  children: ReactNode;
}

/** Relève du squelette par le contenu : un même bord balaie la page, efface l'un et découvre l'autre. */
export function Releve({ squelette, children }: ReleveProps) {
  const pret = Boolean(children);
  const [montre, setMontre] = useState(false);

  useEffect(() => {
    const t = setTimeout(() => setMontre(!pret), pret ? BALAYAGE : DELAI);
    return () => clearTimeout(t);
  }, [pret]);

  return (
    <div className="releve" data-montre={montre || undefined} data-pret={pret || undefined} aria-busy={!pret}>
      <div className="releve__contenu">{children}</div>
      {montre && (
        <div className="releve__squelette" aria-hidden="true">
          {squelette}
        </div>
      )}
      {!pret && (
        <span className="hors-ecran" role="status">
          Chargement
        </span>
      )}
    </div>
  );
}

export function SqueletteStage() {
  return (
    <>
      <span className="os" style={{ width: "min(100%, 28rem)", height: "2.5rem" }} />
      <span className="os" style={{ width: "min(100%, 40rem)", height: "4.5rem" }} />
      <span className="os os--zone" style={{ height: "24rem" }} />
      <div className="colonnes">
        {[0, 1, 2].map((i) => (
          <span key={i} className="os os--zone" style={{ height: "18rem" }} />
        ))}
      </div>
    </>
  );
}

export function SqueletteListe() {
  return (
    <>
      <span className="os" style={{ width: "16rem", height: "2.5rem" }} />
      <span className="os os--zone" style={{ height: "10rem" }} />
    </>
  );
}
