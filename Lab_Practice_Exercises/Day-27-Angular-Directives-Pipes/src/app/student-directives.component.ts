import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student-directives',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <h2>Student List with Department Filter</h2>
    <select [(ngModel)]="selectedDept">
      <option value="ALL">All Departments</option>
      <option value="CSE">CSE</option>
      <option value="ECE">ECE</option>
      <option value="IT">IT</option>
    </select>

    <p>Report Date: {{ today | date:'mediumDate' }} | Fee: {{ tuitionFee | currency:'INR' }}</p>

    <!-- Modern control flow: @if, @for, @switch -->
    @if (filteredStudents.length === 0) {
      <p>No students found for {{ selectedDept }}.</p>
    } @else {
      <ul>
        @for (s of filteredStudents; track s.id) {
          <li [ngClass]="{ 'pass': s.marks >= 40, 'fail': s.marks < 40 }"
              [ngStyle]="{ 'font-weight': s.marks >= 90 ? 'bold' : 'normal' }">
            {{ s.name | uppercase }} ({{ s.email | lowercase }}) — {{ s.marks | number:'1.1-2' }}%
            @switch (true) {
              @case (s.marks >= 90) { <span>— Distinction</span> }
              @case (s.marks >= 75) { <span>— First Class</span> }
              @default { <span>— Standard</span> }
            }
          </li>
        }
      </ul>
    }

    <!-- Traditional structural directives reference -->
    <!--
    <div *ngIf="filteredStudents.length > 0">
      <div *ngFor="let s of filteredStudents" [ngSwitch]="s.dept">
        <span *ngSwitchCase="'CSE'">Computer Science</span>
        <span *ngSwitchDefault>{{ s.dept }}</span>
      </div>
    </div>
    -->
  `,
})
export class StudentDirectivesComponent {
  today = new Date();
  tuitionFee = 45000;
  selectedDept = 'ALL';
  students = [
    { id: 1, name: 'Aarav Sharma', dept: 'CSE', email: 'AARAV@WIPRO.EDU', marks: 92.5 },
    { id: 2, name: 'Priya Nair', dept: 'ECE', email: 'PRIYA@WIPRO.EDU', marks: 81.25 },
    { id: 3, name: 'Rohan Verma', dept: 'IT', email: 'ROHAN@WIPRO.EDU', marks: 38 },
  ];

  get filteredStudents() {
    return this.selectedDept === 'ALL'
      ? this.students
      : this.students.filter((s) => s.dept === this.selectedDept);
  }
}
