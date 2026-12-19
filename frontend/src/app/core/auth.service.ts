import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { Employe, LoginResponse, RegisterRequest } from './models';
import { API } from './api.service';

const KEY = 'amenrh.session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private session = signal<LoginResponse | null>(JSON.parse(localStorage.getItem(KEY) ?? 'null'));

  readonly user = computed<Employe | null>(() => this.session()?.employe ?? null);
  readonly token = computed(() => this.session()?.token ?? null);
  /** Manager, RH ou admin : accès aux écrans de gestion d'équipe et au tableau de bord. */
  readonly estManager = computed(() => ['MANAGER', 'RH', 'ADMIN'].includes(this.user()?.role ?? ''));
  /** Ressources humaines (métier) : valide, saisit les absences, gère les jours fériés. */
  readonly estRh = computed(() => this.user()?.role === 'RH');
  /** Administrateur (technique) : comptes et rôles, désactivation. */
  readonly estAdmin = computed(() => this.user()?.role === 'ADMIN');
  readonly peutGererComptes = computed(() => this.estRh() || this.estAdmin());
  /** Manager ou RH : valider, saisir absences, planifier. */
  readonly peutGerer = computed(() => ['MANAGER', 'RH'].includes(this.user()?.role ?? ''));

  login(email: string, motDePasse: string) {
    return this.http.post<LoginResponse>(`${API}/auth/login`, { email, motDePasse }).pipe(tap(s => this.memoriser(s)));
  }

  inscrire(r: RegisterRequest) {
    return this.http.post<LoginResponse>(`${API}/auth/register`, r).pipe(tap(s => this.memoriser(s)));
  }

  /** Recharge le profil (solde de congés et rôle à jour). */
  refresh() {
    this.http.get<Employe>(`${API}/me`).subscribe(e => {
      const s = this.session();
      if (s) this.memoriser({ ...s, employe: e });
    });
  }

  logout() {
    localStorage.removeItem(KEY);
    this.session.set(null);
    this.router.navigate(['/login']);
  }

  private memoriser(s: LoginResponse) {
    localStorage.setItem(KEY, JSON.stringify(s));
    this.session.set(s);
  }
}
