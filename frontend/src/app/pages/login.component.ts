import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { errMsg } from '../core/api.service';

@Component({
  selector: 'app-login', standalone: true, imports: [FormsModule],
  template: `
  <div class="login-wrap">
    <form class="card login" (ngSubmit)="go()">
      <div class="brand big"><span class="logo">A</span> Amen Bank</div>
      <h2>Gestion des congés, absences et plannings</h2>
      @if (erreur()) { <div class="alert err">{{ erreur() }}</div> }
      <label>Email<input name="email" type="email" [(ngModel)]="email" required autocomplete="username"></label>
      <label>Mot de passe<input name="pwd" type="password" [(ngModel)]="pwd" required autocomplete="current-password"></label>
      <button class="btn primary" [disabled]="busy()">Se connecter</button>
      <details class="demo"><summary>Comptes de démonstration</summary>
        <p>Mot de passe : <code>Amen&#64;2025</code></p>
        <ul>
          @for (c of demo; track c[0]) { <li><a href="#" (click)="$event.preventDefault(); email = c[0]; pwd = 'Amen@2025'">{{ c[0] }}</a> — {{ c[1] }}</li> }
        </ul>
      </details>
    </form>
  </div>`
})
export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  email = ''; pwd = '';
  erreur = signal(''); busy = signal(false);
  demo = [['mohamed.jlassi@amenbank.tn', 'Employé'], ['manager.dsi@amenbank.tn', 'Manager'], ['rh@amenbank.tn', 'Ressources Humaines'], ['admin@amenbank.tn', 'Administrateur']];

  go() {
    this.busy.set(true); this.erreur.set('');
    this.auth.login(this.email, this.pwd).subscribe({
      next: () => this.router.navigate(['/']),
      error: e => { this.erreur.set(e.status === 0 ? 'Serveur injoignable' : errMsg(e)); this.busy.set(false); }
    });
  }
}
