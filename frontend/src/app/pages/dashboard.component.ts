import { Component, inject, signal } from '@angular/core';
import { DatePipe, KeyValuePipe } from '@angular/common';
import { ApiService } from '../core/api.service';
import { Dashboard, TYPES_CONGE } from '../core/models';

@Component({
  selector: 'app-dashboard', standalone: true, imports: [DatePipe, KeyValuePipe],
  template: `
  <h1>Tableau de bord</h1>
  @if (d(); as d) {
    <div class="kpis">
      <div class="card kpi"><span>{{ d.employesActifs }}</span>Employés actifs</div>
      <div class="card kpi warn"><span>{{ d.demandesEnAttente }}</span>Demandes en attente</div>
      <div class="card kpi"><span>{{ d.absentsAujourdhui }}</span>Absents aujourd'hui</div>
      <div class="card kpi"><span>{{ d.absencesCeMois }}</span>Absences ce mois</div>
      <div class="card kpi"><span>{{ d.soldeMoyen }}</span>Solde moyen (jours)</div>
    </div>
    <div class="grid2">
      <div class="card"><h3>Congés approuvés par type (année)</h3>
        @for (t of d.congesParType | keyvalue; track t.key) {
          <div class="bar"><label>{{ label(t.key) }}</label><div><i [style.width.%]="pct(t.value, d)"></i></div><b>{{ t.value }}</b></div>
        } @empty { <p class="muted">Aucun congé approuvé.</p> }
      </div>
      <div class="card"><h3>Prochains congés (30 jours)</h3>
        <table><tbody>
        @for (c of d.prochainsConges; track c.id) {
          <tr><td>{{ c.employeNom }}</td><td>{{ c.dateDebut | date:'dd/MM' }} → {{ c.dateFin | date:'dd/MM' }}</td><td>{{ c.nbJours }} j</td></tr>
        } @empty { <tr><td class="muted">Aucun congé prévu.</td></tr> }
        </tbody></table>
      </div>
    </div>
  }`
})
export class DashboardComponent {
  label(k: string) { return (TYPES_CONGE as Record<string, string>)[k] ?? k; }
  d = signal<Dashboard | null>(null);
  constructor() { inject(ApiService).dashboard().subscribe(x => this.d.set(x)); }
  pct(v: number, d: Dashboard) { return (v / Math.max(...Object.values(d.congesParType))) * 100; }
}
