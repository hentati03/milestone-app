import type { Metadata } from "next";
import { Suspense } from "react";
import { Espace } from "@/components/Espace";
import { SuiviStage } from "./SuiviStage";

export const metadata: Metadata = { title: "Suivi d’un étudiant" };

/** L'identifiant passe en paramètre : l'export statique ne connaît pas les stages à la compilation. */
export default function Page() {
  return (
    <Espace role="ENSEIGNANT">
      <Suspense>
        <SuiviStage />
      </Suspense>
    </Espace>
  );
}
