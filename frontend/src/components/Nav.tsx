"use client";

import Link from "next/link";
import { useEffect, useRef, useState, type ReactNode } from "react";
import { applyDomGlass } from "@/lib/partage/dom-glass";
import { glisseur } from "@/lib/partage/interactions";

interface Lien {
  href: string;
  libelle: string;
  /** Page rendue par Spring Boot : lien ordinaire, sans préchargement par Next.js. */
  serveur?: boolean;
}

interface NavProps {
  nom: string;
  accueil: string;
  liens: Lien[];
  /** `href` du lien correspondant à la page ou à la section affichée. */
  actif?: string;
  /** Barre des espaces connectés : pleine largeur, posée sur un bandeau de la photo. */
  large?: boolean;
  children?: ReactNode;
}

/** Barre de navigation en verre : elle déforme réellement ce qui passe derrière elle. */
export function Nav({ nom, accueil, liens, actif, large, children }: NavProps) {
  const barre = useRef<HTMLElement>(null);
  const onglets = useRef<HTMLElement>(null);
  const repere = useRef<ReturnType<typeof glisseur>>(null);

  useEffect(() => {
    const retirer = applyDomGlass(barre.current, { radius: 28, bezel: 24, depth: 30, frost: large ? 5 : 4 });
    const g = glisseur(onglets.current!, { survol: true, cle: large ? undefined : "milestone.site" });
    repere.current = g;
    return () => {
      retirer();
      g.detruire();
    };
  }, [large]);

  useEffect(() => repere.current?.actualiser(), [actif]);

  return (
    <>
      {large && <div className="bandeau" aria-hidden="true" />}
      <header ref={barre} className={large ? "verre-nav verre-nav--large" : "verre-nav"}>
        <Link className="marque" href={accueil}>
          Milestone
        </Link>
        <nav ref={onglets} className="onglets" aria-label={nom}>
          <span className="glisseur" aria-hidden="true" />
          {liens.map((l) => {
            const Balise = l.serveur ? "a" : Link;
            return (
              <Balise key={l.href} data-onglet href={l.href} aria-current={l.href === actif ? "page" : undefined}>
                {l.libelle}
              </Balise>
            );
          })}
        </nav>
        {children}
      </header>
    </>
  );
}

const SECTIONS = ["etapes", "espaces"];

/** Navigation des pages publiques. Sur l'accueil, le repère suit la section visible. */
export function NavSite({ page }: { page: "accueil" | "a-propos" }) {
  const [section, setSection] = useState<string>();

  useEffect(() => {
    if (page !== "accueil") return;
    const visibles = new Set<string>();
    const vue = new IntersectionObserver(
      (entrees) => {
        for (const e of entrees) {
          if (e.isIntersecting) visibles.add(e.target.id);
          else visibles.delete(e.target.id);
        }
        setSection(SECTIONS.findLast((s) => visibles.has(s)));
      },
      { rootMargin: "-45% 0px -45% 0px" },
    );
    for (const id of SECTIONS) vue.observe(document.getElementById(id)!);
    return () => vue.disconnect();
  }, [page]);

  return (
    <Nav
      nom="Site"
      accueil="/"
      actif={page === "a-propos" ? "/a-propos" : section && `/#${section}`}
      liens={[
        { href: "/#etapes", libelle: "Étapes" },
        { href: "/#espaces", libelle: "Espaces" },
        { href: "/a-propos", libelle: "À propos" },
        { href: "/login", libelle: "Mon espace", serveur: true },
      ]}
    />
  );
}
