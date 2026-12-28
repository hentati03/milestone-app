const jour = new Intl.DateTimeFormat("fr-FR", { day: "numeric", month: "long", year: "numeric" });
const jourHeure = new Intl.DateTimeFormat("fr-FR", {
  weekday: "long",
  day: "numeric",
  month: "long",
  hour: "2-digit",
  minute: "2-digit",
});

/** Accepte « 2027-01-15 » et « 2027-01-15T10:00:00 », toujours lus en heure locale. */
export function formaterJour(iso: string): string {
  return jour.format(new Date(iso.length === 10 ? `${iso}T00:00` : iso));
}

export function formaterJourHeure(iso: string): string {
  return jourHeure.format(new Date(iso));
}
