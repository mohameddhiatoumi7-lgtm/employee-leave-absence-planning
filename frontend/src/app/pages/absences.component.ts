import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, errMsg, iso } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Absence, Employe, TYPES_ABSENCE, TypeAbsence } from '../core/models';

@Component({
  selector: 'app-absences', standalone: true, imports: [FormsModule, DatePipe],
  template: `
  <h1>{{ auth.estManager() ? 'Gestion des absences' : 'Mes absences' }}</h1>
  @if (erreur()) { <div class="alert err">{{ erreur() }}</div> }
  <div [class.grid2]="auth.estManager()">
    @if (auth.estManager()) {
      <form class="card" (ngSubmit)="enregistrer()">
        <h3>Enregistrer une absence</h3>
        <label>Employé
          <select name="e" [(ngModel)]="employeId" required>
            @for (e of employes(); track e.id) { <option [ngValue]="e.id">{{ e.prenom }} {{ e.nom }}</option> }
          </select></label>
        <div class="row">
          <label>Date<input name="d" type="date" [(ngModel)]="date" required></label>
          <label>Durée (heures)<input name="h" type="number" step="0.5" min="0.5" max="24" [(ngModel)]="duree"></label>
        </div>
        <label>Type
          <select name="t" [(ngModel)]="type">@for (t of types; track t[0]) { <option [value]="t[0]">{{ t[1] }}</option> }</select></label>
        <label>Motif<input name="m" [(ngModel)]="motif"></label>
        <label class="chk"><input name="j" type="checkbox" [(ngModel)]="justifiee"> Justifiée</label>
        <button class="btn primary">Enregistrer</button>
      </form>
    }
    <div class="card">
      <table>
        <thead><tr>@if (auth.estManager()) { <th>Employé</th> }<th>Date</th><th>Type</th><th>Durée</th><th>Justifiée</th><th>Motif</th><th></th></tr></thead>
        <tbody>
        @for (a of liste(); track a.id) {
          <tr>
            @if (auth.estManager()) { <td>{{ a.employeNom }}</td> }
            <td>{{ a.date | date:'dd/MM/yy' }}</td><td>{{ types2[a.type] }}</td><td>{{ a.dureeHeures }} h</td>
            <td><span class="badge" [class.APPROUVEE]="a.justifiee" [class.REFUSEE]="!a.justifiee">{{ a.justifiee ? 'Oui' : 'Non' }}</span></td>
            <td>{{ a.motif }}</td>
            <td class="actions">
              @if (auth.estManager()) {
                @if (!a.justifiee) { <button class="btn small" (click)="justifier(a)">Justifier</button> }
                <button class="btn small danger" (click)="supprimer(a)">Supprimer</button>
              }
            </td>
          </tr>
        } @empty { <tr><td colspan="7" class="muted">Aucune absence.</td></tr> }
        </tbody>
      </table>
    </div>
  </div>`
})
export class AbsencesComponent {
  private api = inject(ApiService);
  auth = inject(AuthService);
  types = Object.entries(TYPES_ABSENCE); types2 = TYPES_ABSENCE;
  liste = signal<Absence[]>([]); employes = signal<Employe[]>([]); erreur = signal('');
  employeId: number | null = null; date = iso(new Date()); type: TypeAbsence = 'ABSENCE_INJUSTIFIEE';
  duree = 8; motif = ''; justifiee = false;

  constructor() {
    if (this.auth.estManager()) this.api.employes().subscribe(l => { this.employes.set(l.filter(e => e.actif)); this.employeId = l[0]?.id ?? null; });
    this.charger();
  }
  charger() { (this.auth.estManager() ? this.api.absences() : this.api.mesAbsences()).subscribe(l => this.liste.set(l)); }

  enregistrer() {
    if (this.employeId == null) return;
    this.api.enregistrerAbsence({ employeId: this.employeId, date: this.date, type: this.type, justifiee: this.justifiee, motif: this.motif, dureeHeures: this.duree })
      .subscribe({ next: () => { this.erreur.set(''); this.motif = ''; this.charger(); }, error: e => this.erreur.set(errMsg(e)) });
  }
  justifier(a: Absence) { this.api.justifierAbsence(a.id).subscribe({ next: () => this.charger(), error: e => this.erreur.set(errMsg(e)) }); }
  supprimer(a: Absence) { if (confirm('Supprimer cette absence ?')) this.api.supprimerAbsence(a.id).subscribe({ next: () => this.charger(), error: e => this.erreur.set(errMsg(e)) }); }
}
