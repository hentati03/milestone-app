import type { Metadata } from "next";
import { Espace } from "@/components/Espace";
import { MesEtudiants } from "./MesEtudiants";

export const metadata: Metadata = { title: "Mes étudiants" };

export default function Page() {
  return (
    <Espace role="ENSEIGNANT">
      <MesEtudiants />
    </Espace>
  );
}
