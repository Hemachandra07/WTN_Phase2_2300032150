import { Component, OnInit, ViewChild, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';

export interface StudentRow {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

@Component({
  selector: 'app-student-dialog',
  standalone: true,
  imports: [MatDialogModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Add / Edit Student</h2>
    <mat-dialog-content>Use the form fields to submit student data to Spring Boot.</mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancel</button>
      <button mat-raised-button color="primary" [mat-dialog-close]="true">Save</button>
    </mat-dialog-actions>
  `,
})
export class StudentDialogComponent {}

@Component({
  selector: 'app-material-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatToolbarModule,
    MatSidenavModule,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatDialogModule,
  ],
  template: `
    <mat-toolbar color="primary">
      <span>WTN Student Management Dashboard</span>
      <span class="spacer"></span>
      <button mat-raised-button color="accent" (click)="openDialog()">Add Student</button>
    </mat-toolbar>

    <mat-sidenav-container class="container">
      <mat-sidenav mode="side" opened class="sidenav">
        <p>Dashboard</p>
        <p>Students</p>
        <p>Courses</p>
        <p>Marks</p>
      </mat-sidenav>
      <mat-sidenav-content class="content">
        <mat-form-field appearance="outline">
          <mat-label>Filter students</mat-label>
          <input matInput (keyup)="applyFilter($event)" placeholder="Search name or dept" />
        </mat-form-field>

        <table mat-table [dataSource]="dataSource" matSort>
          <ng-container matColumnDef="studentId"><th mat-header-cell *matHeaderCellDef mat-sort-header>ID</th><td mat-cell *matCellDef="let s">{{ s.studentId }}</td></ng-container>
          <ng-container matColumnDef="studentName"><th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th><td mat-cell *matCellDef="let s">{{ s.studentName }}</td></ng-container>
          <ng-container matColumnDef="department"><th mat-header-cell *matHeaderCellDef mat-sort-header>Dept</th><td mat-cell *matCellDef="let s">{{ s.department }}</td></ng-container>
          <ng-container matColumnDef="email"><th mat-header-cell *matHeaderCellDef>Email</th><td mat-cell *matCellDef="let s">{{ s.email }}</td></ng-container>
          <ng-container matColumnDef="marks"><th mat-header-cell *matHeaderCellDef mat-sort-header>Marks</th><td mat-cell *matCellDef="let s">{{ s.marks }}</td></ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef>Actions</th>
            <td mat-cell *matCellDef="let s">
              <button mat-button color="warn" (click)="deleteStudent(s.studentId)">Delete</button>
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns"></tr>
        </table>
        <mat-paginator [pageSizeOptions]="[5, 10, 20]" showFirstLastButtons />
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
})
export class MaterialDashboardComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly dialog = inject(MatDialog);
  private readonly baseUrl = 'http://localhost:8080/students';

  displayedColumns = ['studentId', 'studentName', 'department', 'email', 'marks', 'actions'];
  dataSource = new MatTableDataSource<StudentRow>([]);

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  ngOnInit(): void {
    this.loadStudents();
  }

  loadStudents(): void {
    this.http.get<StudentRow[]>(this.baseUrl).subscribe((rows) => {
      this.dataSource.data = rows;
      this.dataSource.paginator = this.paginator;
      this.dataSource.sort = this.sort;
    });
  }

  applyFilter(event: Event): void {
    const val = (event.target as HTMLInputElement).value;
    this.dataSource.filter = val.trim().toLowerCase();
  }

  openDialog(): void {
    this.dialog.open(StudentDialogComponent, { width: '420px' }).afterClosed().subscribe((saved) => {
      if (saved) this.loadStudents();
    });
  }

  deleteStudent(id: number): void {
    this.http.delete(`${this.baseUrl}/${id}`).subscribe(() => this.loadStudents());
  }
}
