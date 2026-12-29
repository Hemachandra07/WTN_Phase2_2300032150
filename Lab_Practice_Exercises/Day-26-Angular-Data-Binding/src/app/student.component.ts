import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student-profile',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="profile-card">
      <!-- Interpolation -->
      <h2>{{ student.name }} ({{ student.department }})</h2>
      <!-- Property Binding -->
      <img [src]="avatarUrl" [alt]="student.name" width="80" />
      <p>Marks: {{ student.marks }} / 100</p>
      <!-- Two-way Binding -->
      <label>
        Update Name:
        <input [(ngModel)]="student.name" placeholder="Student name" />
      </label>
      <!-- Event Binding -->
      <button (click)="addBonusMarks()" [disabled]="student.marks >= 100">
        Add +5 Bonus Marks
      </button>
      <p>Last action: {{ message }}</p>
    </div>
  `,
})
export class StudentComponent {
  student = { id: 101, name: 'Aarav Sharma', department: 'CSE', email: 'aarav@wipro.edu', marks: 85 };
  avatarUrl = 'https://via.placeholder.com/80';
  message = 'Ready';

  addBonusMarks(): void {
    this.student.marks = Math.min(100, this.student.marks + 5);
    this.message = `Marks updated to ${this.student.marks}`;
  }
}
