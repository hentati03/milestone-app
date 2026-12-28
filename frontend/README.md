# Milestone, frontend

Next.js 16 et React 19 : accueil, page à propos, espaces enseignant et étudiant. Les données viennent de l'API du backend.

## Prérequis

- Node.js 22 (`node -v`)
- Le [backend](../backend/README.md) lancé sur le port 8081

## Lancer en local

Toutes les commandes partent du dossier `frontend`.

**1. Installer les dépendances** (la première fois, ou quand `package.json` change)

```powershell
npm install
```

**2. Démarrer Next.js**

```powershell
npm run dev
```

**3. Ouvrir** http://localhost:3000. Les modifications du code s'affichent sans recharger la page.

**Arrêter** : `Ctrl+C`.

Sans le backend, seuls l'accueil et la page à propos fonctionnent : la connexion et les espaces ont besoin de lui.

## Comment les deux projets se parlent

Le navigateur n'utilise que le port 3000. Next.js relaie `/login`, `/logout`, `/admin`, `/api` et `/assets` vers Spring Boot. Dans Docker, Nginx fait le même travail.

Si le backend est à une autre adresse :

```powershell
$env:BACKEND_URL = "http://localhost:9090"
npm run dev
```

## Vérifier avant de livrer

```powershell
npm run lint
```

```powershell
npm run build
```

`npm run build` vérifie les types et crée le site statique dans `out`. C'est ce dossier que Nginx sert dans Docker. `npm start` ne s'utilise pas avec un export statique.

## En cas de problème

| Problème | Solution |
|---|---|
| Erreur 500 sur `/login` ou dans un espace | Le backend n'est pas démarré. |
| `Port 3000 is in use` | Next.js choisit un autre port et l'affiche dans la console : ouvrir celui-là. |
| Page qui reste ancienne après une mise à jour | `Ctrl+F5` dans le navigateur. |
