import { Routes } from '@angular/router';
import { inject, Injectable, Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink, RouterOutlet, ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';

export interface StudentDto {
  studentId?: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

@Injectable({ providedIn: 'root' })
export class StudentApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/students';

  getAll(): Observable<StudentDto[]> { return this.http.get<StudentDto[]>(this.baseUrl); }
  getById(id: number): Observable<StudentDto> { return this.http.get<StudentDto>(`${this.baseUrl}/${id}`); }
  create(payload: StudentDto): Observable<StudentDto> { return this.http.post<StudentDto>(this.baseUrl, payload); }
}

@Component({
  selector: 'app-home',
  standalone: true,
  template: `<h2>Home</h2><p>Angular Routing + Spring Boot REST Integration</p>`,
})
export class HomeComponent {}

@Component({
  selector: 'app-student-list',
  standalone: true,
  imports: [RouterLink],
  template: `
    <h2>Students</h2>
    @if (loading) { <p>Loading students...</p> }
    @if (error) { <p class="error">{{ error }}</p> }
    <ul>
      @for (s of students; track s.studentId) {
        <li><a [routerLink]="['/students', s.studentId]">{{ s.studentName }} ({{ s.department }})</a></li>
      }
    </ul>
  `,
})
export class StudentListComponent implements OnInit {
  private readonly api = inject(StudentApiService);
  students: StudentDto[] = [];
  loading = false;
  error = '';

  ngOnInit(): void {
    this.loading = true;
    this.api.getAll().subscribe({
      next: (data) => { this.students = data; this.loading = false; },
      error: (err) => { this.error = `API error: ${err.message}`; this.loading = false; },
    });
  }
}

@Component({
  selector: 'app-student-detail',
  standalone: true,
  template: `<h2>Student Detail</h2><pre>{{ student?.studentName }} – {{ student?.marks }}</pre>`,
})
export class StudentDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(StudentApiService);
  student?: StudentDto;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.api.getById(id).subscribe((s) => (this.student = s));
  }
}

@Component({
  selector: 'app-add-student',
  standalone: true,
  template: `<h2>Add Student</h2><p>Use Reactive/Template form (see Day 32).</p>`,
})
export class AddStudentComponent {}

@Component({
  selector: 'app-nav-shell',
  standalone: true,
  imports: [RouterLink, RouterOutlet],
  template: `
    <nav>
      <a routerLink="/home">Home</a> |
      <a routerLink="/students">Students</a> |
      <a routerLink="/add-student">Add Student</a>
    </nav>
    <router-outlet />
  `,
})
export class NavShellComponent {}

export const appRoutes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: HomeComponent },
  { path: 'students', component: StudentListComponent },
  { path: 'students/:id', component: StudentDetailComponent },
  { path: 'add-student', component: AddStudentComponent },
];
