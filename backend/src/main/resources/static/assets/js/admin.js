import { applyDomGlass } from './dom-glass.js';
import { suivreEnvoi } from './formulaires.js';
import { glisseur, maintenir } from './interactions.js';

const barre = document.querySelector('.verre-nav');
applyDomGlass(barre, { radius: 28, bezel: 24, depth: 30, frost: 5 });
const onglets = barre.querySelector('.onglets');
glisseur(onglets, { survol: true, cle: 'milestone.admin' });
const courant = onglets.querySelector('[aria-current]');
if (courant) onglets.scrollLeft = courant.offsetLeft - (onglets.clientWidth - courant.offsetWidth) / 2;

for (const form of document.querySelectorAll('form[method="post"]')) {
  if (form.dataset.confirmer) {
    maintenir(form.querySelector('button'), () => form.requestSubmit(), form.dataset.confirmer);
  } else {
    suivreEnvoi(form);
  }
}

// Statistiques : chaque nombre part de la dernière valeur vue, le mouvement montre ce qui a changé.
const calme = matchMedia('(prefers-reduced-motion: reduce)').matches;
const format = new Intl.NumberFormat('fr-FR');
document.querySelectorAll('[data-compteur]').forEach((el) => {
  const but = Number(el.dataset.compteur), cle = `milestone.stat.${el.dataset.nom}`;
  const depart = Number(sessionStorage.getItem(cle) ?? 0);
  sessionStorage.setItem(cle, String(but));
  if (calme || depart === but) return;
  const chiffres = el.querySelector('[aria-hidden]'), debut = performance.now();
  const avancer = (maintenant) => {
    const t = Math.min(1, Math.max(0, maintenant - debut) / 750);
    chiffres.textContent = format.format(Math.round(depart + (but - depart) * (1 - (1 - t) ** 3)));
    if (t < 1) requestAnimationFrame(avancer);
  };
  requestAnimationFrame(avancer);
});
