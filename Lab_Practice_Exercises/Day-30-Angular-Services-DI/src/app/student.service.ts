import { Injectable } from '@angular/core';

export interface Student {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

@Injectable({ providedIn: 'root' })
export class StudentService {
  private students: Student[] = [
    { studentId: 1, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@wipro.edu', marks: 91 },
    { studentId: 2, studentName: 'Priya Nair', department: 'ECE', email: 'priya@wipro.edu', marks: 86 },
  ];

  getStudents(): Student[] {
    return [...this.students];
  }

  getStudentById(id: number): Student | undefined {
    return this.students.find((s) => s.studentId === id);
  }

  addStudent(student: Omit<Student, 'studentId'>): Student {
    const nextId = Math.max(0, ...this.students.map((s) => s.studentId)) + 1;
    const created: Student = { studentId: nextId, ...student };
    this.students.push(created);
    return created;
  }

  updateStudent(id: number, updated: Partial<Student>): Student | undefined {
    const idx = this.students.findIndex((s) => s.studentId === id);
    if (idx === -1) return undefined;
    this.students[idx] = { ...this.students[idx], ...updated, studentId: id };
    return this.students[idx];
  }

  deleteStudent(id: number): void {
    this.students = this.students.filter((s) => s.studentId !== id);
  }
}
