import { Component, EventEmitter, Input, Output } from '@angular/core';

export interface StudentInfo {
  id: number;
  name: string;
  department: string;
  marks: number;
}

@Component({
  selector: 'app-student-card',
  standalone: true,
  template: `
    <div class="card" (click)="selectStudent.emit(student)">
      <h4>{{ student.name }}</h4>
      <p>{{ student.department }} | Marks: {{ student.marks }}</p>
    </div>
  `,
})
export class StudentCardComponent {
  @Input({ required: true }) student!: StudentInfo;
  @Output() selectStudent = new EventEmitter<StudentInfo>();
}

@Component({
  selector: 'app-child',
  standalone: true,
  template: `<button (click)="notifyParent()">Notify Parent about {{ student.name }}</button>`,
})
export class ChildComponent {
  @Input() student!: StudentInfo;
  @Output() chosen = new EventEmitter<StudentInfo>();

  notifyParent(): void {
    this.chosen.emit(this.student);
  }
}

@Component({
  selector: 'app-parent',
  standalone: true,
  imports: [StudentCardComponent, ChildComponent],
  template: `
    <h2>Parent Component</h2>
    @for (s of students; track s.id) {
      <app-student-card [student]="s" (selectStudent)="onSelect($event)" />
    }
    @if (selected) {
      <p>Selected: <strong>{{ selected.name }}</strong> ({{ selected.department }})</p>
      <app-child [student]="selected" (chosen)="onSelect($event)" />
    }
  `,
})
export class ParentComponent {
  students: StudentInfo[] = [
    { id: 1, name: 'Aarav', department: 'CSE', marks: 91 },
    { id: 2, name: 'Priya', department: 'ECE', marks: 87 },
    { id: 3, name: 'Rohan', department: 'IT', marks: 79 },
  ];
  selected?: StudentInfo;

  onSelect(student: StudentInfo): void {
    this.selected = student;
  }
}
