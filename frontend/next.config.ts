import type { NextConfig } from "next";
import { PHASE_DEVELOPMENT_SERVER } from "next/constants";

/** Adresse de Spring Boot pendant le développement. En production, Nginx fait ce relais. */
const BACKEND = process.env.BACKEND_URL ?? "http://localhost:8081";

export default function config(phase: string): NextConfig {
  if (phase !== PHASE_DEVELOPMENT_SERVER) {
    // Fichiers statiques uniquement : le rendu des données se fait dans le navigateur (CSR).
    return { output: "export" };
  }
  return {
    async rewrites() {
      return ["/api/:path*", "/admin", "/admin/:path*", "/login", "/logout", "/assets/:path*"].map((source) => ({
        source,
        destination: `${BACKEND}${source}`,
      }));
    },
  };
}
