import { CdkDragDrop, DragDropModule, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin, Subscription } from 'rxjs';
import { BoardApiService } from '../core/board-api.service';
import { Board, ColumnItem, ProjectSummary, TaskItem, User } from '../core/models';
import { RealtimeService } from '../core/realtime.service';
import { environment } from '../../environments/environment';

@Component({
  selector: 'app-board-page',
  imports: [CommonModule, FormsModule, DragDropModule],
  templateUrl: './board-page.component.html',
  styleUrl: './board-page.component.scss'
})
export class BoardPageComponent implements OnInit, OnDestroy {
  projects: ProjectSummary[] = [];
  users: User[] = [];
  board: Board | null = null;
  selectedProjectId: number | null = null;

  newProjectName = '';
  newProjectDescription = '';
  newColumnTitle = '';
  memberCandidateId: number | null = null;

  loading = false;
  errorMessage = '';

  private realtimeSubscription: Subscription | null = null;

  constructor(
    private readonly api: BoardApiService,
    private readonly realtimeService: RealtimeService
  ) {}

  ngOnInit(): void {
    this.initialize();
  }

  ngOnDestroy(): void {
    if (this.realtimeSubscription) {
      this.realtimeSubscription.unsubscribe();
    }
  }

  initialize(): void {
    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      users: this.api.getUsers(),
      projects: this.api.getProjects()
    }).subscribe({
      next: ({ users, projects }) => {
        this.users = users;
        this.projects = projects;

        if (projects.length > 0) {
          this.selectProject(projects[0].id);
        } else if (users.length > 0) {
          this.createStarterProject(users[0].id);
        } else {
          this.errorMessage =
            'Aucun utilisateur disponible. Lance le backend pour generer les donnees de demonstration.';
        }
      },
      error: () => {
        this.loading = false;
        this.errorMessage =
          `Impossible de charger les donnees. Verifie que le backend Spring Boot tourne sur ${environment.apiUrl.replace('/api', '')}.`;
      }
    });
  }

  selectProject(projectId: number | null): void {
    if (projectId == null) {
      return;
    }
    this.selectedProjectId = projectId;
    this.loadBoard(projectId);
    this.connectRealtime(projectId);
  }

  createProject(): void {
    const name = this.newProjectName.trim();
    if (!name) {
      return;
    }

    const ownerId = this.users[0]?.id;
    if (ownerId) {
      this.submitProject(name, ownerId);
      return;
    }

    this.api.getUsers().subscribe({
      next: (users) => {
        this.users = users;
        const fallbackOwnerId = users[0]?.id;
        if (!fallbackOwnerId) {
          this.errorMessage = 'Impossible de creer un projet sans utilisateur.';
          return;
        }
        this.submitProject(name, fallbackOwnerId);
      },
      error: () => {
        this.errorMessage = 'Impossible de charger les utilisateurs pour creer le projet.';
      }
    });
  }

  addColumn(): void {
    if (!this.board) {
      return;
    }
    const title = this.newColumnTitle.trim();
    if (!title) {
      return;
    }

    this.api.createColumn(this.board.projectId, title).subscribe({
      next: () => {
        this.newColumnTitle = '';
      },
      error: () => {
        this.errorMessage = "Impossible d'ajouter la colonne.";
      }
    });
  }

  renameColumn(column: ColumnItem): void {
    const title = prompt('Nouveau nom de colonne', column.title)?.trim();
    if (!title || title === column.title) {
      return;
    }
    this.api.updateColumn(column.id, title).subscribe({
      error: () => {
        this.errorMessage = 'La colonne ne peut pas etre renommee.';
      }
    });
  }

  deleteColumn(column: ColumnItem): void {
    if (!confirm(`Supprimer la colonne "${column.title}" et ses taches ?`)) {
      return;
    }
    this.api.deleteColumn(column.id).subscribe({
      error: () => {
        this.errorMessage = 'La suppression de la colonne a echoue.';
      }
    });
  }

  createTask(column: ColumnItem): void {
    const title = prompt('Titre de la tache')?.trim();
    if (!title) {
      return;
    }
    const description = prompt('Description (optionnelle)')?.trim() ?? null;

    this.api
      .createTask(column.id, {
        title,
        description,
        assigneeId: null,
        dueDate: null
      })
      .subscribe({
        error: () => {
          this.errorMessage = 'La creation de la tache a echoue.';
        }
      });
  }

  editTask(task: TaskItem): void {
    const nextTitle = prompt('Modifier le titre', task.title)?.trim();
    if (!nextTitle) {
      return;
    }
    const nextDescription = prompt('Modifier la description', task.description ?? '')?.trim() ?? null;

    this.api
      .updateTask(task.id, {
        title: nextTitle,
        description: nextDescription,
        assigneeId: task.assigneeId,
        dueDate: task.dueDate
      })
      .subscribe({
        error: () => {
          this.errorMessage = 'La mise a jour de la tache a echoue.';
        }
      });
  }

  deleteTask(task: TaskItem): void {
    if (!confirm(`Supprimer la tache "${task.title}" ?`)) {
      return;
    }
    this.api.deleteTask(task.id).subscribe({
      error: () => {
        this.errorMessage = 'La suppression de la tache a echoue.';
      }
    });
  }

  addMember(): void {
    if (!this.board || this.memberCandidateId == null) {
      return;
    }

    this.api.addMember(this.board.projectId, this.memberCandidateId).subscribe({
      next: () => {
        this.memberCandidateId = null;
      },
      error: () => {
        this.errorMessage = 'Impossible d ajouter ce membre (deja present ou invalide).';
      }
    });
  }

  removeMember(userId: number): void {
    if (!this.board) {
      return;
    }
    this.api.removeMember(this.board.projectId, userId).subscribe({
      error: () => {
        this.errorMessage = 'Impossible de retirer ce membre.';
      }
    });
  }

  dropTask(event: CdkDragDrop<TaskItem[]>, targetColumn: ColumnItem): void {
    if (!this.board) {
      return;
    }
    const movedTask = event.item.data as TaskItem;

    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      transferArrayItem(
        event.previousContainer.data,
        event.container.data,
        event.previousIndex,
        event.currentIndex
      );
    }

    this.api.moveTask(movedTask.id, targetColumn.id, event.currentIndex).subscribe({
      error: () => this.loadBoard(this.board ? this.board.projectId : 0)
    });
  }

  dropColumn(event: CdkDragDrop<ColumnItem[]>): void {
    if (!this.board || event.previousIndex === event.currentIndex) {
      return;
    }

    moveItemInArray(this.board.columns, event.previousIndex, event.currentIndex);
    const ids = this.board.columns.map((column) => column.id);

    this.api.reorderColumns(this.board.projectId, ids).subscribe({
      error: () => this.loadBoard(this.board ? this.board.projectId : 0)
    });
  }

  availableMemberCandidates(): User[] {
    if (!this.board) {
      return [];
    }
    const memberIds = new Set(this.board.members.map((member) => member.userId));
    return this.users.filter((user) => !memberIds.has(user.id));
  }

  taskDropListIds(): string[] {
    return this.board ? this.board.columns.map((column) => `task-list-${column.id}`) : [];
  }

  private createStarterProject(ownerId: number): void {
    this.api
      .createProject({
        name: 'Nouveau projet',
        description: 'Projet genere automatiquement pour demarrer.',
        ownerId
      })
      .subscribe({
        next: (project) => {
          this.projects = [project];
          this.selectProject(project.id);
        },
        error: () => {
          this.loading = false;
          this.errorMessage = 'Impossible de creer un projet initial.';
        }
      });
  }

  private submitProject(name: string, ownerId: number): void {
    this.api
      .createProject({
        name,
        description: this.newProjectDescription.trim(),
        ownerId
      })
      .subscribe({
        next: (project) => {
          this.projects = [...this.projects, project];
          this.newProjectName = '';
          this.newProjectDescription = '';
          this.selectProject(project.id);
        },
        error: () => {
          this.errorMessage = 'La creation du projet a echoue.';
        }
      });
  }

  private connectRealtime(projectId: number): void {
    if (this.realtimeSubscription) {
      this.realtimeSubscription.unsubscribe();
    }

    this.realtimeSubscription = this.realtimeService.watchProject(projectId).subscribe({
      next: (event) => {
        if (event.type === 'BOARD_UPDATED') {
          this.board = event.board;
          this.loading = false;
        }
      },
      error: () => {
        this.errorMessage = 'Canal temps reel indisponible. Le mode manuel continue de fonctionner.';
      }
    });
  }

  private loadBoard(projectId: number): void {
    this.loading = true;
    this.api.getBoard(projectId).subscribe({
      next: (board) => {
        this.board = board;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'Impossible de charger le board selectionne.';
      }
    });
  }
}
