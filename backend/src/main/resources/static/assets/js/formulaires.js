/** Le bouton devient une barre de progression pendant l'envoi, et un second envoi est ignoré. */
export function suivreEnvoi(formulaire) {
  const bouton = formulaire.querySelector('.bouton');
  if (!bouton) return;
  formulaire.addEventListener('submit', (e) => {
    if (bouton.dataset.etat === 'envoi') { e.preventDefault(); return; }
    bouton.dataset.etat = 'envoi';
    const suivi = document.createElement('span');
    suivi.className = 'hors-ecran';
    suivi.setAttribute('role', 'progressbar');
    suivi.setAttribute('aria-label', 'Envoi en cours');
    bouton.after(suivi);
  });
  // Retour arrière du navigateur : la page revient telle qu'elle était.
  addEventListener('pageshow', () => {
    delete bouton.dataset.etat;
    bouton.parentElement.querySelector('[role="progressbar"]')?.remove();
  });
}
