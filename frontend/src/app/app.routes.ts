import { Routes } from '@angular/router';
import { authGuard, gererGuard, managerGuard, rhGuard } from './core/http';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login.component').then(m => m.LoginComponent) },
  { path: 'inscription', loadComponent: () => import('./pages/register.component').then(m => m.RegisterComponent) },
  {
    path: '', canActivate: [authGuard],
    loadComponent: () => import('./pages/shell.component').then(m => m.ShellComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'conges' },
      { path: 'dashboard', canActivate: [managerGuard], loadComponent: () => import('./pages/dashboard.component').then(m => m.DashboardComponent) },
      { path: 'conges', loadComponent: () => import('./pages/conges.component').then(m => m.CongesComponent) },
      { path: 'validation', canActivate: [gererGuard], loadComponent: () => import('./pages/validation.component').then(m => m.ValidationComponent) },
      { path: 'calendrier', loadComponent: () => import('./pages/calendrier.component').then(m => m.CalendrierComponent) },
      { path: 'absences', loadComponent: () => import('./pages/absences.component').then(m => m.AbsencesComponent) },
      { path: 'planning', loadComponent: () => import('./pages/planning.component').then(m => m.PlanningComponent) },
      { path: 'employes', canActivate: [managerGuard], loadComponent: () => import('./pages/employes.component').then(m => m.EmployesComponent) },
      { path: 'jours-feries', canActivate: [rhGuard], loadComponent: () => import('./pages/feries.component').then(m => m.FeriesComponent) }
    ]
  },
  { path: '**', redirectTo: '' }
];
