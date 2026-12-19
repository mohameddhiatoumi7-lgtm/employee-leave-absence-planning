import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errMsg } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Employe, EmployeRequest, ROLES } from '../core/models';

@Component({
  selector: 'app-employes', standalone: true, imports: [FormsModule],
  template: `
  <h1>{{ auth.peutGererComptes() ? 'Gestion des employés' : 'Mon équipe' }}</h1>
  @if (erreur()) { <div class="alert err">{{ erreur() }}</div> }
  @if (auth.peutGererComptes()) { <p><button class="btn primary" (click)="nouveau()">+ Nouvel employé</button></p> }
  @if (form(); as f) {
    <form class="card" (ngSubmit)="sauver()">
      <h3>{{ editId ? 'Modifier' : 'Créer' }} un employé</h3>
      <div class="row3">
        <label>Matricule<input name="mat" [(ngModel)]="f.matricule" required></label>
        <label>Nom<input name="nom" [(ngModel)]="f.nom" required></label>
        <label>Prénom<input name="pre" [(ngModel)]="f.prenom" required></label>
        <label>Email<input name="em" type="email" [(ngModel)]="f.email" required></label>
        <label>Mot de passe {{ editId ? '(laisser vide = inchangé)' : '' }}<input name="pw" type="password" [(ngModel)]="f.motDePasse" [required]="!editId"></label>
        <label>Poste<input name="po" [(ngModel)]="f.poste"></label>
        <label>Département<input name="dep" [(ngModel)]="f.departement"></label>
        <label>Rôle<select name="ro" [(ngModel)]="f.role">@for (r of rolesAutorises(); track r) { <option [value]="r">{{ r }}</option> }</select></label>
        <label>Manager<select name="mg" [(ngModel)]="f.managerId"><option [ngValue]="null">—</option>
          @for (e of managers(); track e.id) { <option [ngValue]="e.id">{{ e.prenom }} {{ e.nom }}</option> }</select></label>
        <label>Solde congés (j)<input name="so" type="number" step="0.5" min="0" [(ngModel)]="f.soldeConges"></label>
      </div>
      <button class="btn primary">Enregistrer</button> <button type="button" class="btn" (click)="form.set(null)">Annuler</button>
    </form>
  }
  <div class="card">
    <table>
      <thead><tr><th>Matricule</th><th>Nom</th><th>Poste</th><th>Département</th><th>Rôle</th><th>Manager</th><th>Solde</th><th></th></tr></thead>
      <tbody>
      @for (e of liste(); track e.id) {
        <tr [class.inactif]="!e.actif">
          <td>{{ e.matricule }}</td><td>{{ e.prenom }} {{ e.nom }}<br><small class="muted">{{ e.email }}</small></td>
          <td>{{ e.poste }}</td><td>{{ e.departement }}</td><td>{{ e.role }}</td><td>{{ e.managerNom }}</td><td>{{ e.soldeConges }}</td>
          <td class="actions">
            @if (auth.peutGererComptes() && (auth.estAdmin() || e.role !== 'ADMIN')) {
              <button class="btn small" (click)="modifier(e)">Modifier</button>
              @if (e.actif && auth.estAdmin()) { <button class="btn small danger" (click)="desactiver(e)">Désactiver</button> }
            }
          </td>
        </tr>
      }
      </tbody>
    </table>
  </div>`
})
export class EmployesComponent {
  private api = inject(ApiService);
  auth = inject(AuthService);
  roles = ROLES;
  liste = signal<Employe[]>([]); erreur = signal('');
  form = signal<EmployeRequest | null>(null);
  editId: number | null = null;
  rolesAutorises = () => this.auth.estAdmin() ? ROLES : ROLES.filter(r => r !== 'ADMIN');
  managers = () => this.liste().filter(e => e.role !== 'EMPLOYE' && e.actif);

  constructor() { this.charger(); }
  charger() { this.api.employes().subscribe(l => this.liste.set(l)); }

  nouveau() {
    this.editId = null;
    this.form.set({ matricule: '', nom: '', prenom: '', email: '', motDePasse: '', poste: '', role: 'EMPLOYE', departement: '', managerId: null, soldeConges: 30 });
  }
  modifier(e: Employe) {
    this.editId = e.id;
    this.form.set({ matricule: e.matricule, nom: e.nom, prenom: e.prenom, email: e.email, motDePasse: '', poste: e.poste, role: e.role,
      departement: e.departement, managerId: e.managerId ?? null, soldeConges: e.soldeConges, actif: e.actif });
  }
  sauver() {
    const f = this.form(); if (!f) return;
    const obs = this.editId ? this.api.modifierEmploye(this.editId, f) : this.api.creerEmploye(f);
    obs.subscribe({ next: () => { this.form.set(null); this.erreur.set(''); this.charger(); }, error: e => this.erreur.set(errMsg(e)) });
  }
  desactiver(e: Employe) {
    if (confirm(`Désactiver ${e.prenom} ${e.nom} ?`)) this.api.desactiverEmploye(e.id).subscribe({ next: () => this.charger(), error: x => this.erreur.set(errMsg(x)) });
  }
}
