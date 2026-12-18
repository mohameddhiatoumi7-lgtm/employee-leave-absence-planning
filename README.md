# Amen Bank — Gestion des congés, absences et plannings

Application web de **gestion des ressources humaines** pour Amen Bank : demandes et validation de congés,
suivi des absences, plannings hebdomadaires des équipes, calendrier d'équipe et tableau de bord RH.

- **Backend** : Spring Boot 3.3 (Java 21), Spring Security + JWT, Spring Data JPA, H2 (démo) ou PostgreSQL
- **Frontend** : Angular 18 (composants standalone, signals, lazy loading)

## Aperçu

| Connexion | Demande de congé | Validation manager |
|---|---|---|
| ![login](docs/screenshots/01-login.png) | ![conges](docs/screenshots/02-mes-conges.png) | ![validation](docs/screenshots/03-validation.png) |

| Planning (manager) | Tableau de bord RH | Calendrier d'équipe |
|---|---|---|
| ![planning](docs/screenshots/04-planning-manager.png) | ![dashboard](docs/screenshots/06-dashboard.png) | ![calendrier](docs/screenshots/07-calendrier.png) |

## Fonctionnalités

### Congés
- Demande de congé (annuel, maladie, maternité, paternité, exceptionnel, sans solde) avec **calcul automatique des jours ouvrés**
  (week-ends et jours fériés exclus) affiché avant envoi.
- Contrôles métier : dates cohérentes, pas de chevauchement avec une autre demande, **solde suffisant** pour le congé annuel,
  pas de congé annuel dans le passé.
- **Circuit de validation** : le manager direct (ou la RH) approuve ou refuse avec commentaire ; on ne peut pas valider sa propre demande.
- Le solde est **débité à l'approbation** et **restitué en cas d'annulation** d'un congé futur.
- Calendrier d'équipe mensuel (congés approuvés + jours fériés).

### Absences
- Saisie par le manager / la RH (maladie, retard, absence injustifiée, mission, formation…), durée en heures, justification.
- Chaque employé consulte ses propres absences.

### Plannings
- Grille hebdomadaire par employé : Matin, Après-midi, Journée, Télétravail, Repos (horaires associés).
- Le manager planifie son équipe, la RH tout le monde, l'employé consulte le sien.
- Refus d'affecter un employé en congé approuvé ou de planifier un dimanche travaillé.

### Administration
- Gestion des employés (création, modification, désactivation logique, rôle, manager, solde) — RH/Admin.
- Gestion des jours fériés (les fêtes religieuses variables sont saisies chaque année) — RH/Admin.
- Tableau de bord : effectif, demandes en attente, absents du jour, absences du mois, solde moyen, congés par type, prochains congés.

## Rôles et droits

| Fonction | EMPLOYE | MANAGER | RH | ADMIN |
|---|:-:|:-:|:-:|:-:|
| Demander / annuler ses congés, voir son planning et ses absences | ✅ | ✅ | ✅ | ✅ |
| Calendrier d'équipe | ✅ | ✅ | ✅ | ✅ |
| Valider les congés | — | son équipe | tous | tous |
| Saisir absences / affecter le planning | — | son équipe | tous | tous |
| Tableau de bord | — | ✅ | ✅ | ✅ |
| Gérer employés et jours fériés | — | — | ✅ | ✅ |

## Architecture

```
gestion_employees/
├── backend/                     API REST Spring Boot
│   └── src/main/java/tn/amenbank/rh/
│       ├── config/              Sécurité (JWT, CORS), données de démo
│       ├── security/            Génération et filtre de jetons JWT
│       ├── model/               Entités JPA (Employe, DemandeConge, Absence, PlanningEntry, JourFerie…)
│       ├── repository/          Spring Data JPA
│       ├── service/             Règles métier (soldes, chevauchements, droits)
│       ├── controller/          Endpoints REST
│       ├── dto/                 Objets d'échange validés (Bean Validation)
│       └── exception/           Gestion globale des erreurs (JSON {message})
├── frontend/                    Application Angular
│   └── src/app/
│       ├── core/                Modèles, services API, authentification, intercepteur HTTP, guards
│       └── pages/               Écrans (login, congés, validation, calendrier, absences, planning, employés…)
├── docs/screenshots/
└── docker-compose.yml           PostgreSQL optionnel
```

### API REST principale (préfixe `/api`, JWT `Authorization: Bearer …`)

| Méthode | Endpoint | Accès |
|---|---|---|
| POST | `/auth/login` | public |
| GET | `/me` | connecté |
| GET / POST | `/employes` | Manager+ / RH |
| PUT / DELETE | `/employes/{id}` | RH |
| POST | `/conges` | connecté |
| GET | `/conges/mes-demandes`, `/conges/calendrier`, `/conges/jours-ouvres` | connecté |
| GET | `/conges/a-traiter` | Manager+ |
| PUT | `/conges/{id}/approuver`, `/refuser` | Manager+ (périmètre vérifié) |
| PUT | `/conges/{id}/annuler` | propriétaire ou RH |
| GET / POST | `/absences`, `/absences/mes-absences` | Manager+ / connecté |
| PUT / DELETE | `/absences/{id}/justifier`, `/absences/{id}` | Manager+ |
| GET / POST / DELETE | `/planning` | lecture : connecté (filtrée) ; écriture : Manager+ |
| GET | `/dashboard` | Manager+ |
| GET / POST / DELETE | `/jours-feries` | lecture connecté ; écriture RH |

Erreurs : JSON `{ "message": "…" }` avec codes 400 (règle métier / validation), 401, 403, 404.

## Installation et lancement

Prérequis : **Java 21**, **Maven 3.9+**, **Node.js 20+** et npm.

### 1. Backend (port 8080)

```bash
cd backend
mvn spring-boot:run
```

Par défaut la base **H2 en mémoire** est utilisée et remplie avec des données de démonstration
(console H2 : http://localhost:8080/h2-console, JDBC `jdbc:h2:mem:amenrh`, utilisateur `sa`, sans mot de passe).

### 2. Frontend (port 4200)

```bash
cd frontend
npm install
npm start
```

Ouvrir http://localhost:4200. L'URL de l'API est définie dans `frontend/src/app/core/api.service.ts` (`API`).

### Comptes de démonstration

Mot de passe commun : `Amen@2025`

| Email | Rôle |
|---|---|
| `mohamed.jlassi@amenbank.tn` | Employé (DSI, manager : Ahmed Mansouri) |
| `ines.benammar@amenbank.tn`, `yassine.khelifi@amenbank.tn`, `rim.chaabane@amenbank.tn` | Employés |
| `manager.dsi@amenbank.tn` / `manager.agence@amenbank.tn` | Managers |
| `rh@amenbank.tn` | Ressources humaines |
| `admin@amenbank.tn` | Administrateur |

### Scénario de démonstration
1. Connectez-vous en **Mohamed Jlassi** → *Mes congés* → créez une demande (le nombre de jours ouvrés s'affiche).
2. Déconnectez-vous, connectez-vous en **manager.dsi** → *Validation des demandes* → approuvez.
3. Revenez en Mohamed : statut « Approuvée », solde diminué. Le congé apparaît dans le *Calendrier d'équipe*.
4. En **rh@amenbank.tn** : tableau de bord, gestion des employés, jours fériés.

### Passer à PostgreSQL

```bash
docker compose up -d
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

Variables : `DB_URL`, `DB_USER`, `DB_PASSWORD`. Pour une base vide de production, mettre `app.seed-demo-data=false`.

## Tests

```bash
cd backend && mvn test          # tests d'intégration (auth, droits, cycle congé, solde, planning)
cd frontend && npx ng build     # compilation de production
```

## Sécurité

- Mots de passe hachés avec **BCrypt**, authentification **stateless JWT** (24 h), CORS restreint à l'origine du front.
- Autorisations par rôle (`@PreAuthorize`) **et** contrôle de périmètre dans les services (un manager ne voit/valide que son équipe).
- **Avant toute mise en production** : définir `JWT_SECRET` (variable d'environnement), changer les mots de passe de démo,
  désactiver `seed-demo-data` et la console H2, servir l'application en HTTPS.

## Pistes d'évolution
- Notifications email (nouvelle demande, décision), export PDF/Excel, congés demi-journée,
  report de solde annuel, intégration SSO/LDAP de la banque, migrations Flyway.
