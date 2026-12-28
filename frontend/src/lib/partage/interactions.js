/** Micro-interactions partagées par les pages Thymeleaf et Next.js. Aucune dépendance. */

const ACTIF = '[aria-current]:not([aria-current="false"]), :has(:checked)';

/**
 * Repère qui glisse d'un onglet à l'autre : le bord avant part vite, le bord arrière le rattrape.
 * Le conteneur contient un `.glisseur` et des `[data-onglet]`.
 * @param {HTMLElement} conteneur
 * @param {{ survol?: boolean, cle?: string }} options `survol` : le repère suit la souris et le focus ;
 *   `cle` : retient l'onglet précédent pour que le repère glisse aussi après un changement de page.
 */
export function glisseur(conteneur, { survol = false, cle } = {}) {
  const repere = /** @type {HTMLElement} */ (conteneur.querySelector('.glisseur'));
  const onglets = () => /** @type {HTMLElement[]} */ ([...conteneur.querySelectorAll('[data-onglet]')]);
  const actif = () => onglets().find((o) => o.matches(ACTIF));
  let gauche = 0, visible = false;

  /** @param {HTMLElement | undefined} onglet */
  function placer(onglet, anime = true) {
    repere.toggleAttribute('data-visible', Boolean(onglet));
    if (!onglet) { visible = false; return; }
    const l = onglet.offsetLeft;
    const fige = !anime || !visible;
    if (fige) repere.style.transition = 'none';
    repere.dataset.sens = l >= gauche ? 'droite' : 'gauche';
    repere.style.left = `${l}px`;
    repere.style.right = `${conteneur.clientWidth - l - onglet.offsetWidth}px`;
    if (fige) { void repere.offsetWidth; repere.style.transition = ''; }
    gauche = l;
    visible = true;
  }

  function actualiser() {
    const onglet = actif();
    if (cle && onglet) sessionStorage.setItem(cle, onglet.textContent ?? '');
    placer(onglet);
  }

  const avant = cle && sessionStorage.getItem(cle);
  if (avant) placer(onglets().find((o) => o.textContent === avant), false);
  actualiser();

  const fin = new AbortController(), on = { signal: fin.signal };
  conteneur.addEventListener('change', actualiser, on);
  conteneur.closest('form')?.addEventListener('reset', () => setTimeout(actualiser), on);
  if (survol) {
    const viser = (/** @type {Event} */ e) => {
      const cible = /** @type {Element} */ (e.target).closest('[data-onglet]');
      if (cible) placer(/** @type {HTMLElement} */ (cible));
    };
    if (matchMedia('(hover: hover) and (pointer: fine)').matches) {
      conteneur.addEventListener('pointerover', viser, on);
      conteneur.addEventListener('pointerleave', () => placer(actif()), on);
    }
    conteneur.addEventListener('focusin', (e) => {
      if (/** @type {Element} */ (e.target).matches(':focus-visible')) viser(e);
    }, on);
    conteneur.addEventListener('focusout', () => placer(actif()), on);
  }
  const taille = new ResizeObserver(() => placer(actif(), false));
  taille.observe(conteneur);
  onglets().forEach((o) => taille.observe(o));

  return { actualiser, detruire() { fin.abort(); taille.disconnect(); } };
}

/**
 * Action irréversible : le bouton se remplit tant qu'il est maintenu, et se vide si on relâche.
 * Fonctionne à la souris, au doigt et avec Entrée ou Espace. Une activation sans maintien possible
 * (lecteur d'écran, commande vocale) pose la question dans une fenêtre de confirmation.
 * @param {HTMLElement} bouton
 * @param {() => void} confirmer
 * @param {string} question
 */
export function maintenir(bouton, confirmer, question) {
  const fin = new AbortController(), on = { signal: fin.signal };
  const debut = () => { bouton.dataset.maintien = ''; };
  const arret = () => { delete bouton.dataset.maintien; };
  const touche = (/** @type {KeyboardEvent} */ e) => e.key === 'Enter' || e.key === ' ';

  bouton.addEventListener('pointerdown', (e) => { if (e.button === 0) debut(); }, on);
  for (const type of ['pointerup', 'pointerleave', 'pointercancel', 'blur']) bouton.addEventListener(type, arret, on);
  bouton.addEventListener('contextmenu', (e) => e.preventDefault(), on);
  bouton.addEventListener('keydown', (e) => {
    if (!touche(e)) return;
    e.preventDefault();
    if (!e.repeat) debut();
  }, on);
  bouton.addEventListener('keyup', (e) => { if (touche(e)) { e.preventDefault(); arret(); } }, on);
  bouton.addEventListener('click', (e) => {
    e.preventDefault();
    if (e.detail === 0 && window.confirm(question)) confirmer();
  }, on);
  bouton.addEventListener('transitionend', (e) => {
    if (e.pseudoElement !== '::before' || bouton.dataset.maintien === undefined) return;
    arret();
    confirmer();
  }, on);
  return () => fin.abort();
}
