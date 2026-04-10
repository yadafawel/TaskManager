export interface User {
  id: number;
  name: string;
  email: string;
}

export interface ProjectSummary {
  id: number;
  name: string;
  description: string;
  ownerId: number;
  ownerName: string;
  createdAt: string;
}

export type ProjectRole = 'OWNER' | 'MEMBER';

export interface Member {
  userId: number;
  name: string;
  email: string;
  role: ProjectRole;
  joinedAt: string;
}

export interface TaskItem {
  id: number;
  title: string;
  description: string;
  position: number;
  columnId: number;
  assigneeId: number | null;
  assigneeName: string | null;
  dueDate: string | null;
  updatedAt: string;
}

export interface ColumnItem {
  id: number;
  title: string;
  position: number;
  tasks: TaskItem[];
}

export interface Board {
  projectId: number;
  projectName: string;
  projectDescription: string;
  members: Member[];
  columns: ColumnItem[];
}

export interface WsEvent {
  type: string;
  projectId: number;
  board: Board;
}
