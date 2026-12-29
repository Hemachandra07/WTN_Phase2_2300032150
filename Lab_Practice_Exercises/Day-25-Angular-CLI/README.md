# Day 25 – Angular Overview and Angular CLI

## Setup Commands
```bash
npm install -g @angular/cli
ng new student-angular-app
cd student-angular-app
ng serve -o
```

## Project Structure
- `src/`: Application source code, styles, and `index.html`.
- `src/app/`: Root and feature components, services, routes.
- `public/` / `assets/`: Static files (images, icons).
- `angular.json`: Angular CLI workspace and build configuration.
- `package.json`: Dependencies and npm scripts.
- `src/main.ts`: Bootstraps the standalone `AppComponent`.

Components implemented in `src/app/components.ts`: `HeaderComponent`, `FooterComponent`, `HomeComponent`, `StudentComponent`.
