import type { Metadata } from "next";
import type { ReactNode } from "react";
import "@/styles/milestone.css";
import "@/styles/espace.css";

export const metadata: Metadata = {
  title: { default: "Milestone, le suivi des stages", template: "%s | Milestone" },
  description: "Suivez votre stage étape par étape, du sujet à la soutenance.",
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="fr">
      <body>{children}</body>
    </html>
  );
}
