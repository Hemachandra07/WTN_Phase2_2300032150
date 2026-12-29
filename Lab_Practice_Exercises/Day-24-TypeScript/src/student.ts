// Interfaces, Classes, Inheritance, and Array of Student Objects
export interface Gradable {
  getGrade(): string;
}

export class Person {
  constructor(public name: string, public email: string) {}

  describe(): string {
    return `${this.name} <${this.email}>`;
  }
}

export class Student extends Person implements Gradable {
  constructor(
    public studentId: number,
    name: string,
    email: string,
    public department: string,
    public marks: number
  ) {
    super(name, email);
  }

  getGrade(): string {
    if (this.marks >= 90) return 'A+';
    if (this.marks >= 75) return 'A';
    if (this.marks >= 60) return 'B';
    if (this.marks >= 40) return 'C';
    return 'F';
  }

  display(): void {
    console.log(
      `[${this.studentId}] ${this.describe()} | Dept: ${this.department} | Marks: ${this.marks} | Grade: ${this.getGrade()}`
    );
  }
}

const students: Student[] = [
  new Student(1, 'Aarav Sharma', 'aarav@wipro.edu', 'CSE', 92.5),
  new Student(2, 'Priya Nair', 'priya@wipro.edu', 'ECE', 84.0),
  new Student(3, 'Rohan Verma', 'rohan@wipro.edu', 'IT', 71.0),
  new Student(4, 'Divya Patel', 'divya@wipro.edu', 'CSE', 96.0),
];

console.log('=== Student Records ===');
students.forEach((s) => s.display());
