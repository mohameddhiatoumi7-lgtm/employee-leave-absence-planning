import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Absence, Conge, Dashboard, Employe, EmployeRequest, JourFerie, PlanningEntry, Shift, TypeAbsence, TypeConge } from './models';

export const API = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  dashboard() { return this.http.get<Dashboard>(`${API}/dashboard`); }

  employes() { return this.http.get<Employe[]>(`${API}/employes`); }
  creerEmploye(r: EmployeRequest) { return this.http.post<Employe>(`${API}/employes`, r); }
  modifierEmploye(id: number, r: EmployeRequest) { return this.http.put<Employe>(`${API}/employes/${id}`, r); }
  desactiverEmploye(id: number) { return this.http.delete<void>(`${API}/employes/${id}`); }

  mesConges() { return this.http.get<Conge[]>(`${API}/conges/mes-demandes`); }
  congesATraiter() { return this.http.get<Conge[]>(`${API}/conges/a-traiter`); }
  calendrier(debut: string, fin: string) {
    return this.http.get<Conge[]>(`${API}/conges/calendrier`, { params: new HttpParams().set('debut', debut).set('fin', fin) });
  }
  joursOuvres(debut: string, fin: string) {
    return this.http.get<{ jours: number }>(`${API}/conges/jours-ouvres`, { params: new HttpParams().set('debut', debut).set('fin', fin) });
  }
  demanderConge(r: { type: TypeConge; dateDebut: string; dateFin: string; motif?: string }) { return this.http.post<Conge>(`${API}/conges`, r); }
  approuver(id: number, commentaire?: string) { return this.http.put<Conge>(`${API}/conges/${id}/approuver`, { commentaire }); }
  refuser(id: number, commentaire?: string) { return this.http.put<Conge>(`${API}/conges/${id}/refuser`, { commentaire }); }
  annuler(id: number) { return this.http.put<Conge>(`${API}/conges/${id}/annuler`, {}); }

  mesAbsences() { return this.http.get<Absence[]>(`${API}/absences/mes-absences`); }
  absences() { return this.http.get<Absence[]>(`${API}/absences`); }
  enregistrerAbsence(r: { employeId: number; date: string; type: TypeAbsence; justifiee: boolean; motif?: string; dureeHeures?: number }) {
    return this.http.post<Absence>(`${API}/absences`, r);
  }
  justifierAbsence(id: number) { return this.http.put<Absence>(`${API}/absences/${id}/justifier`, {}); }
  supprimerAbsence(id: number) { return this.http.delete<void>(`${API}/absences/${id}`); }

  planning(debut: string, fin: string) {
    return this.http.get<PlanningEntry[]>(`${API}/planning`, { params: new HttpParams().set('debut', debut).set('fin', fin) });
  }
  affecter(r: { employeId: number; date: string; shift: Shift; note?: string }) { return this.http.post<PlanningEntry>(`${API}/planning`, r); }
  supprimerPlanning(id: number) { return this.http.delete<void>(`${API}/planning/${id}`); }

  feries(annee: number) { return this.http.get<JourFerie[]>(`${API}/jours-feries`, { params: new HttpParams().set('annee', annee) }); }
  ajouterFerie(r: { date: string; libelle: string }) { return this.http.post<JourFerie>(`${API}/jours-feries`, r); }
  supprimerFerie(id: number) { return this.http.delete<void>(`${API}/jours-feries/${id}`); }
}

export function iso(d: Date): string {
  const m = `${d.getMonth() + 1}`.padStart(2, '0'), j = `${d.getDate()}`.padStart(2, '0');
  return `${d.getFullYear()}-${m}-${j}`;
}
export function errMsg(e: any): string { return e?.error?.message ?? 'Une erreur est survenue'; }
