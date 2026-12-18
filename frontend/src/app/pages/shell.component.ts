import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-shell', standalone: true, imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
  <aside class="side">
    <div class="brand"><span class="logo">A</span> Amen Bank<small>Espace RH</small></div>
    <nav>
      @if (auth.estManager()) { <a routerLink="/dashboard" routerLinkActive="on">Tableau de bord</a> }
      <a routerLink="/conges" routerLinkActive="on">Mes congés</a>
      @if (auth.estManager()) { <a routerLink="/validation" routerLinkActive="on">Validation des demandes</a> }
      <a routerLink="/calendrier" routerLinkActive="on">Calendrier d'équipe</a>
      <a routerLink="/absences" routerLinkActive="on">Absences</a>
      <a routerLink="/planning" routerLinkActive="on">Planning</a>
      @if (auth.estManager()) { <a routerLink="/employes" routerLinkActive="on">Employés</a> }
      @if (auth.estRh()) { <a routerLink="/jours-feries" routerLinkActive="on">Jours fériés</a> }
    </nav>
    <div class="me">
      <strong>{{ auth.user()?.prenom }} {{ auth.user()?.nom }}</strong>
      <span>{{ auth.user()?.role }} · {{ auth.user()?.departement }}</span>
      <span>Solde : <b>{{ auth.user()?.soldeConges }} j</b></span>
      <button class="btn small" (click)="auth.logout()">Déconnexion</button>
    </div>
  </aside>
  <main class="main"><router-outlet /></main>`
})
export class ShellComponent {
  auth = inject(AuthService);
  constructor() { this.auth.refresh(); }
}
