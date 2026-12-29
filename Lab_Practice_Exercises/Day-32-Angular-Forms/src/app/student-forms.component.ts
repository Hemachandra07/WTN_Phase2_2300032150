import { Component, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-student-forms',
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule],
  template: `
    <h2>1. Template-Driven Form</h2>
    <form #tdForm="ngForm" (ngSubmit)="submitTemplate(tdForm.value)">
      <input name="studentName" ngModel required minlength="2" placeholder="Name" #name="ngModel" />
      @if (name.invalid && name.touched) { <small>Name is required (min 2 chars).</small> }
      <input name="email" ngModel required email placeholder="Email" #email="ngModel" />
      @if (email.invalid && email.touched) { <small>Enter a valid email.</small> }
      <button type="submit" [disabled]="tdForm.invalid">Submit Template Form</button>
    </form>

    <h2>2. Reactive Form</h2>
    <form [formGroup]="reactiveForm" (ngSubmit)="submitReactive()">
      <input formControlName="studentName" placeholder="Student Name" />
      @if (reactiveForm.get('studentName')?.invalid && reactiveForm.get('studentName')?.touched) {
        <small>Student name (min 3 letters) is required.</small>
      }
      <input formControlName="department" placeholder="Department (e.g. CSE)" />
      <input formControlName="email" type="email" placeholder="Email" />
      @if (reactiveForm.get('email')?.errors?.['email']) { <small>Valid email required.</small> }
      <input formControlName="marks" type="number" placeholder="Marks (0-100)" />
      @if (reactiveForm.get('marks')?.invalid && reactiveForm.get('marks')?.touched) {
        <small>Marks must be between 0 and 100.</small>
      }
      <button type="submit" [disabled]="reactiveForm.invalid">Save to Spring Boot API</button>
    </form>
  `,
})
export class StudentFormsComponent {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);

  reactiveForm = this.fb.group({
    studentName: ['', [Validators.required, Validators.minLength(3), Validators.pattern(/^[a-zA-Z\s]+$/)]],
    department: ['CSE', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    marks: [80, [Validators.required, Validators.min(0), Validators.max(100)]],
  });

  submitTemplate(value: unknown): void {
    console.log('Template-driven payload:', value);
  }

  submitReactive(): void {
    if (this.reactiveForm.valid) {
      this.http.post('http://localhost:8080/students', this.reactiveForm.value).subscribe({
        next: (res) => console.log('Saved to backend:', res),
        error: (err) => console.error('Failed to save:', err),
      });
    }
  }
}
