import { applyDomGlass } from './dom-glass.js';
import { suivreEnvoi } from './formulaires.js';
import { glisseur } from './interactions.js';
import { createLiquidGlass } from './liquid-glass.js';

const nav = document.querySelector('.verre-nav');
applyDomGlass(nav, { radius: 28, bezel: 24, depth: 30, frost: 1 });
glisseur(nav.querySelector('.onglets'), { survol: true });

const scene = document.querySelector('.connexion');
const carte = scene.querySelector('.connexion__carte');
const toile = scene.querySelector('canvas');
const form = carte.querySelector('form');
const motDePasse = form.elements.password;
const refus = carte.querySelector('.message--erreur') !== null;

/* Afficher le mot de passe : la barre se trace sur l'œil. */
const oeil = carte.querySelector('.oeil');
oeil.hidden = false;
oeil.addEventListener('click', () => {
  const montrer = motDePasse.type === 'password';
  motDePasse.type = montrer ? 'text' : 'password';
  oeil.setAttribute('aria-label', montrer ? 'Masquer le mot de passe' : 'Afficher le mot de passe');
  oeil.toggleAttribute('data-ouvert', montrer);
});
form.addEventListener('submit', () => { motDePasse.type = 'password'; });
suivreEnvoi(form);

/* Verre : le décor (photo, nom, bâtiment devant le nom) est composé dans une image que la carte déforme. */
const verre = createLiquidGlass(toile, carte, {
  draggable: false, radius: 36, bezel: 64, depth: 72, split: .045, frost: 2, tint: .16,
});
if (verre) preparer().catch(() => verre.destroy());

async function preparer() {
  const charger = async (src) => { const i = new Image(); i.src = src; await i.decode(); return i; };
  const [photo, batiment] = await Promise.all([
    charger('/hero.webp'), charger('/hero-cutout.webp'), document.fonts.load('900 100px Overpass', 'Milestone'),
  ]);
  const decor = document.createElement('canvas'), ctx = decor.getContext('2d');
  let taille = '';
  const composer = () => {
    const l = scene.clientWidth, h = scene.clientHeight;
    const haut = carte.offsetTop, cle = `${l}x${h}x${haut}`;
    if (!l || !h || taille === cle) return;
    taille = cle;
    const e = Math.min(devicePixelRatio || 1, 2048 / l, 2048 / h);
    decor.width = Math.round(l * e); decor.height = Math.round(h * e);
    ctx.setTransform(e, 0, 0, e, 0, 0);
    const etroit = l < 768, s = Math.max(l / photo.width, h / photo.height);
    const w = photo.width * s, t = photo.height * s, x = (l - w) * (etroit ? .8 : .5), y = (h - t) * .3;
    ctx.drawImage(photo, x, y, w, t);
    // Seul le pied des lettres entre dans la carte : il se courbe sur le bord et laisse le titre lisible.
    const base = haut + 46, corps = Math.min(l * .225, (base - 92) / .7);
    ctx.font = `900 ${corps}px Overpass`;
    ctx.letterSpacing = `${corps * -.055}px`;
    ctx.textAlign = 'center';
    ctx.fillStyle = getComputedStyle(scene).getPropertyValue('--nom');
    ctx.fillText('Milestone', l / 2, base);
    ctx.drawImage(batiment, x, y, w, t);
    verre.set(etroit ? { tint: .4, frost: 5 } : { tint: .16, frost: 2 });
    verre.setBackdrop(decor, { slide: false });
  };
  composer();
  const taillesSuivies = new ResizeObserver(composer);
  taillesSuivies.observe(scene);
  taillesSuivies.observe(carte);
  scene.dataset.verre = '';
  // Identifiants refusés : la carte encaisse un coup et revient en place.
  if (refus) { verre.moveTo(-26, 0); setTimeout(() => verre.moveTo(0, 0), 110); }
}
