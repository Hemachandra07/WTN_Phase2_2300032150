# Day 14 – Introduction to React and Project Setup

## Setup (Vite – Modern Alternative to Deprecated CRA)
```bash
npm create vite@latest student-react-app -- --template react
cd student-react-app
npm install
npm run dev
```

## Project Structure Notes
- `package.json`: Project metadata, dependencies (`react`, `react-dom`), and npm scripts (`dev`, `build`, `preview`).
- `src/`: Application source code (components, styles, hooks, API helpers).
- `public/`: Static assets served verbatim at `/`.
- `src/main.jsx`: Entry point that mounts `<App />` to `#root` using `createRoot`.
- `src/App.jsx`: Root component composing the UI.

## Exercise 4
`src/Welcome.jsx` renders student name, ID, department, and email.
