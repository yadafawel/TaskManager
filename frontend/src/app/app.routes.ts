import { Routes } from '@angular/router';
import { BoardPageComponent } from './pages/board-page.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'board' },
  { path: 'board', component: BoardPageComponent },
  { path: '**', redirectTo: 'board' }
];
