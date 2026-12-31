# Milestone, frontend

Next.js 16 and React 19: home page, about page, teacher and student spaces. The data comes from the backend API.

## Prerequisites

- Node.js 22 (`node -v`)
- The [backend](../backend/README.md) running on port 8081

## Run locally

Run all commands from the `frontend` folder.

**1. Install the dependencies** (the first time, or when `package.json` changes)

```powershell
npm install
```

**2. Start Next.js**

```powershell
npm run dev
```

**3. Open** http://localhost:3000. Code changes appear without reloading the page.

**Stop**: `Ctrl+C`.

Without the backend, only the home and about pages work: login and the teacher and student spaces need it.

## How the two projects communicate

The browser only uses port 3000. Next.js forwards `/login`, `/logout`, `/admin`, `/api` and `/assets` to Spring Boot. In Docker, Nginx does the same job.

If the backend is at another address:

```powershell
$env:BACKEND_URL = "http://localhost:9090"
npm run dev
```

## Check before delivering

```powershell
npm run lint
```

```powershell
npm run build
```

`npm run build` checks the types and creates the static site in `out`. This is the folder that Nginx serves in Docker. `npm start` does not work with a static export.

## Troubleshooting

| Problem | Solution |
|---|---|
| Error 500 on `/login` or in a teacher or student space | The backend is not running. |
| `Port 3000 is in use` | Next.js picks another port and shows it in the console: open that one. |
| Page still showing the old version after an update | `Ctrl+F5` in the browser. |
