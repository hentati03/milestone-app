/** Erreur renvoyée par l'API (RFC 9457). `erreurs` associe un message à chaque champ invalide. */
export class ErreurApi extends Error {
  constructor(
    message: string,
    readonly statut: number,
    readonly erreurs: Record<string, string> = {},
  ) {
    super(message);
  }
}

type Methode = "GET" | "POST" | "PUT" | "DELETE";

/** Jeton déposé par Spring Security dans un cookie, à renvoyer en en-tête pour chaque écriture. */
function jetonCsrf(): string {
  const cookie = document.cookie.split("; ").find((c) => c.startsWith("XSRF-TOKEN="));
  return cookie ? decodeURIComponent(cookie.slice("XSRF-TOKEN=".length)) : "";
}

async function envoyer(url: string, methode: Methode, corps?: unknown): Promise<Response> {
  const entetes: Record<string, string> = { Accept: "application/json" };
  if (methode !== "GET") entetes["X-XSRF-TOKEN"] = jetonCsrf();
  if (corps !== undefined) entetes["Content-Type"] = "application/json";
  try {
    return await fetch(url, {
      method: methode,
      headers: entetes,
      body: corps === undefined ? undefined : JSON.stringify(corps),
    });
  } catch {
    throw new ErreurApi("Le serveur ne répond pas. Vérifiez votre connexion et réessayez.", 0);
  }
}

export async function api<T>(url: string, methode: Methode = "GET", corps?: unknown): Promise<T> {
  const reponse = await envoyer(url, methode, corps);
  if (reponse.status === 401) {
    window.location.assign("/login");
    return new Promise<T>(() => {}); // la page est en train de changer
  }
  if (!reponse.ok) {
    const probleme = await reponse.json().catch(() => ({}));
    const message =
      probleme.detail ??
      (reponse.status === 403
        ? "Votre compte ne donne pas accès à cette page."
        : "Le serveur a rencontré une erreur. Réessayez dans un instant.");
    throw new ErreurApi(message, reponse.status, probleme.erreurs);
  }
  return reponse.json() as Promise<T>;
}

export async function seDeconnecter(): Promise<void> {
  await envoyer("/logout", "POST");
  window.location.assign("/login?logout");
}

export function messageErreur(erreur: unknown): string {
  return erreur instanceof ErreurApi ? erreur.message : "Une erreur inattendue s'est produite.";
}
