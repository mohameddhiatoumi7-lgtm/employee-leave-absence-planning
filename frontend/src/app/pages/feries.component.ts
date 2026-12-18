import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, errMsg } from '../core/api.service';
import { JourFerie } from '../core/models';

@Component({
  selector: 'app-feries', standalone: true, imports: [FormsModule, DatePipe],
  template: `
  <h1>Jours fériés</h1>
  @if (erreur()) { <div class="alert err">{{ erreur() }}</div> }
  <div class="grid2">
    <form class="card" (ngSubmit)="ajouter()">
      <h3>Ajouter un jour férié</h3>
      <p class="muted">Les fêtes religieuses (Aïd, Mouled…) varient chaque année : à saisir ici. Elles sont exclues du décompte des congés.</p>
      <label>Date<input name="d" type="date" [(ngModel)]="date" required></label>
      <label>Libellé<input name="l" [(ngModel)]="libelle" required></label>
      <button class="btn primary">Ajouter</button>
    </form>
    <div class="card">
      <div class="toolbar"><button class="btn small" (click)="annee.set(annee() - 1); charger()">‹</button><strong>{{ annee() }}</strong>
        <button class="btn small" (click)="annee.set(annee() + 1); charger()">›</button></div>
      <table><tbody>
      @for (f of liste(); track f.id) {
        <tr><td>{{ f.date | date:'EEE dd/MM/yyyy' }}</td><td>{{ f.libelle }}</td><td><button class="btn small danger" (click)="supprimer(f)">Supprimer</button></td></tr>
      } @empty { <tr><td class="muted">Aucun jour férié.</td></tr> }
      </tbody></table>
    </div>
  </div>`
})
export class FeriesComponent {
  private api = inject(ApiService);
  annee = signal(new Date().getFullYear());
  liste = signal<JourFerie[]>([]); erreur = signal('');
  date = ''; libelle = '';
  constructor() { this.charger(); }
  charger() { this.api.feries(this.annee()).subscribe(l => this.liste.set(l)); }
  ajouter() { this.api.ajouterFerie({ date: this.date, libelle: this.libelle }).subscribe({ next: () => { this.date = this.libelle = ''; this.erreur.set(''); this.charger(); }, error: e => this.erreur.set(errMsg(e)) }); }
  supprimer(f: JourFerie) { this.api.supprimerFerie(f.id).subscribe({ next: () => this.charger(), error: e => this.erreur.set(errMsg(e)) }); }
}
