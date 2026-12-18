import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ApiService, errMsg } from '../core/api.service';
import { Conge, STATUTS, TYPES_CONGE } from '../core/models';

@Component({
  selector: 'app-validation', standalone: true, imports: [DatePipe],
  template: `
  <h1>Validation des demandes de congé</h1>
  @if (erreur()) { <div class="alert err">{{ erreur() }}</div> }
  <div class="card">
    <table>
      <thead><tr><th>Employé</th><th>Type</th><th>Période</th><th>Jours</th><th>Motif</th><th>Statut</th><th></th></tr></thead>
      <tbody>
      @for (c of liste(); track c.id) {
        <tr>
          <td>{{ c.employeNom }}<br><small class="muted">{{ c.departement }}</small></td>
          <td>{{ types[c.type] }}</td>
          <td>{{ c.dateDebut | date:'dd/MM/yy' }} → {{ c.dateFin | date:'dd/MM/yy' }}</td>
          <td>{{ c.nbJours }}</td><td>{{ c.motif }}</td>
          <td><span class="badge {{ c.statut }}">{{ statuts[c.statut] }}</span></td>
          <td class="actions">
            @if (c.statut === 'EN_ATTENTE') {
              <button class="btn small primary" (click)="approuver(c)">Approuver</button>
              <button class="btn small danger" (click)="refuser(c)">Refuser</button>
            }
          </td>
        </tr>
      } @empty { <tr><td colspan="7" class="muted">Aucune demande.</td></tr> }
      </tbody>
    </table>
  </div>`
})
export class ValidationComponent {
  private api = inject(ApiService);
  types = TYPES_CONGE; statuts = STATUTS;
  liste = signal<Conge[]>([]); erreur = signal('');
  constructor() { this.charger(); }
  charger() { this.api.congesATraiter().subscribe(l => this.liste.set(l)); }
  approuver(c: Conge) { this.api.approuver(c.id).subscribe({ next: () => this.charger(), error: e => this.erreur.set(errMsg(e)) }); }
  refuser(c: Conge) {
    const m = prompt('Motif du refus (optionnel) :');
    if (m === null) return;
    this.api.refuser(c.id, m).subscribe({ next: () => this.charger(), error: e => this.erreur.set(errMsg(e)) });
  }
}
