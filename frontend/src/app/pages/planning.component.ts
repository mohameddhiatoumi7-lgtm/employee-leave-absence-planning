import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errMsg, iso } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Employe, PlanningEntry, SHIFTS, Shift } from '../core/models';

@Component({
  selector: 'app-planning', standalone: true, imports: [FormsModule],
  template: `
  <h1>Planning hebdomadaire</h1>
  @if (erreur()) { <div class="alert err">{{ erreur() }}</div> }
  <div class="toolbar">
    <button class="btn small" (click)="move(-1)">‹</button>
    <strong>Semaine du {{ lundi() }}</strong>
    <button class="btn small" (click)="move(1)">›</button>
  </div>
  <div class="card scroll">
    <table class="plan">
      <thead><tr><th>Employé</th>@for (j of jours(); track j.date) { <th>{{ j.label }}</th> }</tr></thead>
      <tbody>
      @for (r of lignes(); track r.id) {
        <tr>
          <td>{{ r.nom }}</td>
          @for (j of jours(); track j.date) {
            <td [class.we]="j.we">
              @if (auth.estManager()) {
                <select [ngModel]="valeur(r.id, j.date)" (ngModelChange)="affecter(r.id, j.date, $event)">
                  <option value="">—</option>
                  @for (s of shifts; track s[0]) { <option [value]="s[0]">{{ s[1] }}</option> }
                </select>
              } @else { <span class="shift {{ valeur(r.id, j.date) }}">{{ libelle(valeur(r.id, j.date)) }}</span> }
            </td>
          }
        </tr>
      } @empty { <tr><td colspan="8" class="muted">Aucun planning.</td></tr> }
      </tbody>
    </table>
  </div>`
})
export class PlanningComponent {
  private api = inject(ApiService);
  auth = inject(AuthService);
  shifts = Object.entries(SHIFTS);
  debut = signal(this.lundiDe(new Date()));
  entries = signal<PlanningEntry[]>([]);
  equipe = signal<Employe[]>([]);
  erreur = signal('');

  lundi = computed(() => this.debut().toLocaleDateString('fr-FR'));
  jours = computed(() => Array.from({ length: 7 }, (_, i) => {
    const d = new Date(this.debut()); d.setDate(d.getDate() + i);
    return { date: iso(d), label: d.toLocaleDateString('fr-FR', { weekday: 'short', day: '2-digit', month: '2-digit' }), we: i >= 5 };
  }));
  lignes = computed(() => {
    const m = new Map<number, string>();
    const me = this.auth.user();
    if (me) m.set(me.id, `${me.prenom} ${me.nom}`);
    this.equipe().forEach(e => m.set(e.id, `${e.prenom} ${e.nom}`));
    this.entries().forEach(e => m.set(e.employeId, e.employeNom));
    return [...m].map(([id, nom]) => ({ id, nom }));
  });

  constructor() {
    if (this.auth.estManager()) this.api.employes().subscribe(l => this.equipe.set(l.filter(e => e.actif)));
    this.charger();
  }

  private lundiDe(d: Date) { const x = new Date(d.getFullYear(), d.getMonth(), d.getDate()); x.setDate(x.getDate() - ((x.getDay() + 6) % 7)); return x; }
  move(n: number) { const d = new Date(this.debut()); d.setDate(d.getDate() + 7 * n); this.debut.set(d); this.charger(); }
  charger() {
    const fin = new Date(this.debut()); fin.setDate(fin.getDate() + 6);
    this.api.planning(iso(this.debut()), iso(fin)).subscribe(l => this.entries.set(l));
  }

  entree(emp: number, date: string) { return this.entries().find(e => e.employeId === emp && e.date === date); }
  valeur(emp: number, date: string): string { return this.entree(emp, date)?.shift ?? ''; }
  libelle(v: string) { return v ? SHIFTS[v as Shift] : ''; }

  affecter(emp: number, date: string, shift: string) {
    this.erreur.set('');
    const ex = this.entree(emp, date);
    if (!shift) { if (ex) this.api.supprimerPlanning(ex.id).subscribe({ next: () => this.charger(), error: e => this.fail(e) }); return; }
    this.api.affecter({ employeId: emp, date, shift: shift as Shift }).subscribe({ next: () => this.charger(), error: e => this.fail(e) });
  }
  private fail(e: any) { this.erreur.set(errMsg(e)); this.charger(); }
}
