# CivicPulse Frontend

Stage one: a homepage built with React, TypeScript, Vite, and Tailwind CSS.
The homepage is currently static. The events section is a placeholder empty state and is not connected to a backend.

## Start the development server

Run these commands in PowerShell:

```powershell
cd G:\Coding\CivicPulse_Rebuild\frontend
npm.cmd install
npm.cmd run dev -- --host 127.0.0.1 --port 5173 --strictPort
```

- `cd`: enter the frontend directory.
- `npm.cmd install`: install dependencies. You do not need to repeat this on every start.
- `npm.cmd run dev`: start the development server. Saving code updates the page automatically.
- `--host 127.0.0.1`: allow access from this computer only.
- `--port 5173 --strictPort`: use port 5173 and report an error if it is already in use.

Open http://127.0.0.1:5173/ and check for the CivicPulse brand, green welcome section, and "No public events yet" message.
Click "Browse community events" to jump to the events section. Press Ctrl+C to stop the server in your terminal.
If the port is already in use, check whether a development server is already running.

On Windows, use `npm.cmd` to avoid PowerShell script execution restrictions on `npm.ps1`.
The project uses `.npmrc` to store downloaded packages in the parent directory's `.npm-cache` folder, avoiding permission issues with the global cache.

## Project files

- `src/App.tsx`: homepage content and layout, styled with Tailwind classes.
- `src/index.css`: Tailwind import and global font settings.
- `src/main.tsx`: mount the React application in the HTML page.
- `index.html`: HTML entry point, English language declaration, and browser tab title.
- `vite.config.ts`: enable the React and Tailwind plugins.
- `package.json`: dependencies and project commands.

## Checks

```powershell
npm.cmd run build
npm.cmd run lint
```

`build` checks TypeScript and generates production files in `dist`; `lint` checks for common code issues.
Later stages will add registration and login, event creation, administrator approval, and public event data.
