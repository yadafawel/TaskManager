import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Board, ColumnItem, Member, ProjectSummary, TaskItem, User } from './models';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class BoardApiService {
  private readonly baseUrl = environment.apiUrl;

  constructor(private readonly http: HttpClient) {}

  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.baseUrl}/users`);
  }

  getProjects(): Observable<ProjectSummary[]> {
    return this.http.get<ProjectSummary[]>(`${this.baseUrl}/projects`);
  }

  createProject(payload: { name: string; description: string; ownerId: number }): Observable<ProjectSummary> {
    return this.http.post<ProjectSummary>(`${this.baseUrl}/projects`, payload);
  }

  getBoard(projectId: number): Observable<Board> {
    return this.http.get<Board>(`${this.baseUrl}/projects/${projectId}/board`);
  }

  addMember(projectId: number, userId: number): Observable<Member> {
    return this.http.post<Member>(`${this.baseUrl}/projects/${projectId}/members`, {
      userId,
      role: 'MEMBER'
    });
  }

  removeMember(projectId: number, userId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/projects/${projectId}/members/${userId}`);
  }

  createColumn(projectId: number, title: string): Observable<ColumnItem> {
    return this.http.post<ColumnItem>(`${this.baseUrl}/projects/${projectId}/columns`, { title });
  }

  updateColumn(columnId: number, title: string): Observable<ColumnItem> {
    return this.http.put<ColumnItem>(`${this.baseUrl}/columns/${columnId}`, { title });
  }

  deleteColumn(columnId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/columns/${columnId}`);
  }

  reorderColumns(projectId: number, columnIds: number[]): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/projects/${projectId}/columns/reorder`, { columnIds });
  }

  createTask(
    columnId: number,
    payload: { title: string; description: string | null; assigneeId: number | null; dueDate: string | null }
  ): Observable<TaskItem> {
    return this.http.post<TaskItem>(`${this.baseUrl}/columns/${columnId}/tasks`, payload);
  }

  updateTask(
    taskId: number,
    payload: { title: string; description: string | null; assigneeId: number | null; dueDate: string | null }
  ): Observable<TaskItem> {
    return this.http.put<TaskItem>(`${this.baseUrl}/tasks/${taskId}`, payload);
  }

  moveTask(taskId: number, targetColumnId: number, targetPosition: number): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/tasks/${taskId}/move`, {
      targetColumnId,
      targetPosition
    });
  }

  deleteTask(taskId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/tasks/${taskId}`);
  }
}
