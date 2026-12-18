import { Component, computed, inject, signal } from '@angular/core';
import { ApiService, iso } from '../core/api.service';
import { Conge, JourFerie } from '../core/models';

@Component({
  selector: 'app-calendrier', standalone: true, imports: [],
  template: `
  <h1>Calendrier d'équipe</h1>
  <div class="toolbar">
    <button class="btn small" (click)="move(-1)">‹</button>
    <strong class="cap">{{ titre() }}</strong>
    <button class="btn small" (click)="move(1)">›</button>
  </div>
  <div class="cal">
    @for (j of ['Lun','Mar','Mer','Jeu','Ven','Sam','Dim']; track j) { <div class="cal-h">{{ j }}</div> }
    @for (c of cases(); track $index) {
      <div class="cal-c" [class.out]="!c.dans" [class.we]="c.we" [class.ferie]="c.ferie">
        <span class="n">{{ c.jour }}</span>
        @if (c.ferie) { <em>{{ c.ferie }}</em> }
        @for (x of c.conges; track x.id) { <div class="pill">{{ x.employeNom }}</div> }
      </div>
    }
  </div>
  <p class="muted">Congés approuvés uniquement. Les jours fériés sont signalés en rouge.</p>`
})
export class CalendrierComponent {
  private api = inject(ApiService);
  mois = signal(new Date(new Date().getFullYear(), new Date().getMonth(), 1));
  conges = signal<Conge[]>([]);
  feries = signal<JourFerie[]>([]);
  titre = computed(() => this.mois().toLocaleDateString('fr-FR', { month: 'long', year: 'numeric' }));

  cases = computed(() => {
    const m = this.mois();
    const debut = new Date(m); debut.setDate(1 - ((m.getDay() + 6) % 7));
    return Array.from({ length: 42 }, (_, i) => {
      const d = new Date(debut); d.setDate(debut.getDate() + i);
      const s = iso(d);
      return {
        jour: d.getDate(), dans: d.getMonth() === m.getMonth(), we: d.getDay() === 0 || d.getDay() === 6,
        ferie: this.feries().find(f => f.date === s)?.libelle,
        conges: this.conges().filter(c => c.dateDebut <= s && c.dateFin >= s)
      };
    });
  });

  constructor() { this.charger(); }
  move(n: number) { const m = this.mois(); this.mois.set(new Date(m.getFullYear(), m.getMonth() + n, 1)); this.charger(); }
  charger() {
    const m = this.mois();
    const debut = new Date(m); debut.setDate(1 - ((m.getDay() + 6) % 7));
    const fin = new Date(debut); fin.setDate(debut.getDate() + 41);
    this.api.calendrier(iso(debut), iso(fin)).subscribe(l => this.conges.set(l));
    this.api.feries(m.getFullYear()).subscribe(l => this.feries.set(l));
  }
}
