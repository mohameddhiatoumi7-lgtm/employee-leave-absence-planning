export type Role = 'EMPLOYE' | 'MANAGER' | 'RH' | 'ADMIN';
export type TypeConge = 'ANNUEL' | 'MALADIE' | 'MATERNITE' | 'PATERNITE' | 'EXCEPTIONNEL' | 'SANS_SOLDE';
export type StatutConge = 'EN_ATTENTE' | 'APPROUVEE' | 'REFUSEE' | 'ANNULEE';
export type TypeAbsence = 'MALADIE' | 'RETARD' | 'ABSENCE_INJUSTIFIEE' | 'MISSION' | 'FORMATION' | 'AUTRE';
export type Shift = 'MATIN' | 'APRES_MIDI' | 'JOURNEE' | 'TELETRAVAIL' | 'REPOS';

export interface Employe {
  id: number; matricule: string; nom: string; prenom: string; email: string; poste?: string;
  role: Role; departement?: string; managerId?: number; managerNom?: string; soldeConges: number; actif: boolean;
}
export interface EmployeRequest {
  matricule: string; nom: string; prenom: string; email: string; motDePasse?: string; poste?: string;
  role: Role; departement?: string; managerId?: number | null; soldeConges?: number; actif?: boolean;
}
export interface Conge {
  id: number; employeId: number; employeNom: string; departement?: string; type: TypeConge;
  dateDebut: string; dateFin: string; nbJours: number; motif?: string; statut: StatutConge;
  commentaireValidateur?: string; validateurNom?: string; dateDemande: string; dateDecision?: string;
}
export interface Absence {
  id: number; employeId: number; employeNom: string; date: string; type: TypeAbsence;
  justifiee: boolean; motif?: string; dureeHeures: number;
}
export interface PlanningEntry {
  id: number; employeId: number; employeNom: string; date: string; shift: Shift;
  heureDebut?: string; heureFin?: string; note?: string;
}
export interface JourFerie { id: number; date: string; libelle: string; }
export interface Dashboard {
  employesActifs: number; demandesEnAttente: number; absentsAujourdhui: number; absencesCeMois: number;
  soldeMoyen: number; congesParType: Record<string, number>; prochainsConges: Conge[];
}
export interface LoginResponse { token: string; employe: Employe; }
export interface RegisterRequest { nom: string; prenom: string; email: string; motDePasse: string; poste?: string; departement?: string; }

export const TYPES_CONGE: Record<TypeConge, string> = {
  ANNUEL: 'Congé annuel', MALADIE: 'Congé maladie', MATERNITE: 'Congé maternité', PATERNITE: 'Congé paternité',
  EXCEPTIONNEL: 'Congé exceptionnel', SANS_SOLDE: 'Congé sans solde'
};
export const STATUTS: Record<StatutConge, string> = {
  EN_ATTENTE: 'En attente', APPROUVEE: 'Approuvée', REFUSEE: 'Refusée', ANNULEE: 'Annulée'
};
export const TYPES_ABSENCE: Record<TypeAbsence, string> = {
  MALADIE: 'Maladie', RETARD: 'Retard', ABSENCE_INJUSTIFIEE: 'Absence injustifiée', MISSION: 'Mission',
  FORMATION: 'Formation', AUTRE: 'Autre'
};
export const SHIFTS: Record<Shift, string> = {
  MATIN: 'Matin (08h-14h)', APRES_MIDI: 'Après-midi (12h-18h)', JOURNEE: 'Journée (08h-17h)',
  TELETRAVAIL: 'Télétravail', REPOS: 'Repos'
};
export const ROLES: Role[] = ['EMPLOYE', 'MANAGER', 'RH', 'ADMIN'];
