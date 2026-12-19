import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { errMsg } from '../core/api.service';

@Component({
  selector: 'app-register', standalone: true, imports: [FormsModule, RouterLink],
  template: `
  <div class="login-wrap">
    <form class="card login wide" (ngSubmit)="go()">
      <div class="brand big"><span class="logo">A</span> Amen Bank</div>
      <h2>Créer un compte</h2>
      @if (erreur()) { <div class="alert err">{{ erreur() }}</div> }
      <div class="row">
        <label>Prénom<input name="pre" [(ngModel)]="f.prenom" required></label>
        <label>Nom<input name="nom" [(ngModel)]="f.nom" required></label>
      </div>
      <label>Email professionnel<input name="em" type="email" [(ngModel)]="f.email" required autocomplete="email"></label>
      <div class="row">
        <label>Poste<input name="po" [(ngModel)]="f.poste"></label>
        <label>Département<input name="dep" [(ngModel)]="f.departement"></label>
      </div>
      <div class="row">
        <label>Mot de passe (8 caractères minimum)<input name="pw" type="password" [(ngModel)]="f.motDePasse" required minlength="8" autocomplete="new-password"></label>
        <label>Confirmation<input name="pw2" type="password" [(ngModel)]="confirmation" required autocomplete="new-password"></label>
      </div>
      <p class="muted hint">Votre compte est créé avec le rôle Employé. Un administrateur ou la RH attribuera ensuite votre manager et vos droits.</p>
      <button class="btn primary" [disabled]="busy()">Créer mon compte</button>
      <p class="switch">Déjà inscrit ? <a routerLink="/login">Se connecter</a></p>
    </form>
  </div>`
})
export class RegisterComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  f = { prenom: '', nom: '', email: '', poste: '', departement: '', motDePasse: '' };
  confirmation = '';
  erreur = signal(''); busy = signal(false);

  go() {
    if (this.f.motDePasse !== this.confirmation) { this.erreur.set('Les mots de passe ne correspondent pas'); return; }
    this.busy.set(true); this.erreur.set('');
    this.auth.inscrire(this.f).subscribe({
      next: () => this.router.navigate(['/']),
      error: e => { this.erreur.set(e.status === 0 ? 'Serveur injoignable' : errMsg(e)); this.busy.set(false); }
    });
  }
}
