import { Component } from '@angular/core';

@Component({
  selector: 'app-header',
  standalone: true,
  template: `<header><h1>Student Portal (Angular)</h1></header>`,
})
export class HeaderComponent {}

@Component({
  selector: 'app-footer',
  standalone: true,
  template: `<footer><p>© 2026 Wipro TalentNext</p></footer>`,
})
export class FooterComponent {}

@Component({
  selector: 'app-home',
  standalone: true,
  template: `<section><h2>Welcome to the Student Management Dashboard</h2></section>`,
})
export class HomeComponent {}

@Component({
  selector: 'app-student',
  standalone: true,
  template: `<section><h2>Student Module</h2><p>Manage student profiles, courses, and marks.</p></section>`,
})
export class StudentComponent {}
