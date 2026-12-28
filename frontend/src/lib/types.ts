/** Miroir des DTO exposés par l'API Spring Boot. */
export type Role = "ADMIN" | "ENSEIGNANT" | "ETUDIANT";
export type StatutStage = "EN_COURS" | "TERMINE" | "ANNULE";
export type StatutEtape = "A_FAIRE" | "SOUMISE" | "A_REPRENDRE" | "VALIDEE";
export type StatutReunion = "PLANIFIEE" | "TENUE" | "ANNULEE";
export type TypeObservation = "OBSERVATION" | "RECOMMANDATION";

export interface Utilisateur {
  id: number;
  nomComplet: string;
  email: string;
  role: Role;
}

export interface Etape {
  id: number;
  ordre: number;
  libelle: string;
  description: string | null;
  statut: StatutEtape;
  courante: boolean;
  messageEtudiant: string | null;
  commentaireEncadrant: string | null;
  soumiseLe: string | null;
  traiteeLe: string | null;
}

export interface StageResume {
  id: number;
  sujet: string;
  statut: StatutStage;
  dateDebut: string;
  dateFin: string;
  progression: number;
  etudiant: string;
  filiere: string;
  entreprise: string;
  encadrant: string | null;
  etapes: Etape[];
}

export interface Contact {
  id: number;
  nom: string;
  precision: string;
  email: string | null;
  telephone: string | null;
}

export interface Reunion {
  id: number;
  dateHeure: string;
  lieu: string;
  ordreDuJour: string;
  compteRendu: string | null;
  statut: StatutReunion;
}

export interface Observation {
  id: number;
  type: TypeObservation;
  contenu: string;
  auteur: string;
  creeeLe: string;
}

export interface Avancement {
  id: number;
  pourcentage: number;
  travaux: string;
  difficultes: string | null;
  declareLe: string;
}

export interface Livrable {
  id: number;
  titre: string;
  url: string | null;
  description: string | null;
  deposeLe: string;
}

export interface StageDetail {
  id: number;
  sujet: string;
  description: string | null;
  statut: StatutStage;
  dateDebut: string;
  dateFin: string;
  progression: number;
  etudiant: Contact;
  entreprise: Contact;
  encadrant: Contact | null;
  etapes: Etape[];
  reunions: Reunion[];
  observations: Observation[];
  avancements: Avancement[];
  livrables: Livrable[];
}
