import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, errMsg } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Conge, STATUTS, TYPES_CONGE, TypeConge } from '../core/models';

@Component({
  selector: 'app-conges', standalone: true, imports: [FormsModule, DatePipe],
  template: `
  <h1>Mes congés</h1>
  <div class="grid2">
    <form class="card" (ngSubmit)="envoyer()">
      <h3>Nouvelle demande</h3>
      <p class="muted">Solde de congés annuels : <b>{{ auth.user()?.soldeConges }} jour(s)</b></p>
      @if (msg()) { <div class="alert" [class.err]="isErr()" [class.ok]="!isErr()">{{ msg() }}</div> }
      <label>Type
        <select name="type" [(ngModel)]="type">
          @for (t of types; track t[0]) { <option [value]="t[0]">{{ t[1] }}</option> }
        </select></label>
      <div class="row">
        <label>Du<input name="d" type="date" [(ngModel)]="debut" (ngModelChange)="calc()" required></label>
        <label>Au<input name="f" type="date" [(ngModel)]="fin" (ngModelChange)="calc()" required></label>
      </div>
      @if (jours() !== null) { <p>Durée : <b>{{ jours() }} jour(s) ouvré(s)</b> <small class="muted">(week-ends et jours fériés exclus)</small></p> }
      <label>Motif<textarea name="m" rows="2" [(ngModel)]="motif"></textarea></label>
      <button class="btn primary">Envoyer la demande</button>
    </form>
    <div class="card">
      <h3>Historique</h3>
      <table>
        <thead><tr><th>Type</th><th>Période</th><th>Jours</th><th>Statut</th><th></th></tr></thead>
        <tbody>
        @for (c of liste(); track c.id) {
          <tr>
            <td>{{ types2[c.type] }}</td>
            <td>{{ c.dateDebut | date:'dd/MM/yy' }} → {{ c.dateFin | date:'dd/MM/yy' }}</td>
            <td>{{ c.nbJours }}</td>
            <td><span class="badge {{ c.statut }}" [title]="c.commentaireValidateur ?? ''">{{ statuts[c.statut] }}</span></td>
            <td>@if (c.statut === 'EN_ATTENTE' || c.statut === 'APPROUVEE') { <button class="btn small" (click)="annuler(c)">Annuler</button> }</td>
          </tr>
        } @empty { <tr><td colspan="5" class="muted">Aucune demande.</td></tr> }
        </tbody>
      </table>
    </div>
  </div>`
})
export class CongesComponent {
  private api = inject(ApiService);
  auth = inject(AuthService);
  types = Object.entries(TYPES_CONGE); types2 = TYPES_CONGE; statuts = STATUTS;
  type: TypeConge = 'ANNUEL'; debut = ''; fin = ''; motif = '';
  jours = signal<number | null>(null); liste = signal<Conge[]>([]);
  msg = signal(''); isErr = signal(false);

  constructor() { this.charger(); }
  charger() { this.api.mesConges().subscribe(l => this.liste.set(l)); }

  calc() {
    if (this.debut && this.fin && this.fin >= this.debut) this.api.joursOuvres(this.debut, this.fin).subscribe(r => this.jours.set(r.jours));
    else this.jours.set(null);
  }

  envoyer() {
    this.api.demanderConge({ type: this.type, dateDebut: this.debut, dateFin: this.fin, motif: this.motif }).subscribe({
      next: () => { this.flash('Demande envoyée à votre manager.', false); this.debut = this.fin = this.motif = ''; this.jours.set(null); this.charger(); },
      error: e => this.flash(errMsg(e), true)
    });
  }

  annuler(c: Conge) {
    if (!confirm('Annuler cette demande ?')) return;
    this.api.annuler(c.id).subscribe({ next: () => { this.charger(); this.auth.refresh(); }, error: e => this.flash(errMsg(e), true) });
  }

  private flash(m: string, err: boolean) { this.msg.set(m); this.isErr.set(err); }
}
