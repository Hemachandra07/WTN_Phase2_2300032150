// TypeScript Fundamentals: Variables, Data Types, Arrays, Functions, Loops, Conditions
const batchName: string = 'Wipro TalentNext 2026';
let totalStudents: number = 4;
const isActive: boolean = true;
const departments: string[] = ['CSE', 'ECE', 'IT', 'MECH'];

function calculateGrade(marks: number): string {
  if (marks >= 90) return 'A+';
  if (marks >= 75) return 'A';
  if (marks >= 60) return 'B';
  if (marks >= 40) return 'C';
  return 'F';
}

console.log(`Batch: ${batchName} | Active: ${isActive} | Count: ${totalStudents}`);
console.log('Departments:');
for (const dept of departments) {
  console.log(` - ${dept}`);
}

const sampleMarks: number[] = [92, 78, 64, 35];
for (let i = 0; i < sampleMarks.length; i++) {
  console.log(`Student ${i + 1}: marks=${sampleMarks[i]}, grade=${calculateGrade(sampleMarks[i])}`);
}
