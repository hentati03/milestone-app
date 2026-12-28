import type { Metadata } from "next";
import { Espace } from "@/components/Espace";
import { MonStage } from "./MonStage";

export const metadata: Metadata = { title: "Mon stage" };

export default function Page() {
  return (
    <Espace role="ETUDIANT">
      <MonStage />
    </Espace>
  );
}
