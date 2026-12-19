# Amen Bank — Gestion des congés, absences et plannings

> Projet **local** (poste de développement / démonstration) : pas de déploiement, pas de Docker.

Application web de **gestion des ressources humaines** pour Amen Bank : demandes et validation de congés,
suivi des absences, plannings hebdomadaires des équipes, calendrier d'équipe et tableau de bord RH.

- **Backend** : Spring Boot 3.3 (Java 21), Spring Security + JWT, Spring Data JPA, base H2 en mémoire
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
| Valider / refuser les congés | — | son équipe | tous | — |
| Saisir absences / affecter le planning | — | son équipe | tous | — |
| Tableau de bord (lecture) | — | ✅ | ✅ | ✅ |
| Créer / modifier un employé (rôles EMPLOYE, MANAGER, RH) | — | — | ✅ | ✅ |
| Attribuer ou modifier le rôle ADMIN | — | — | — | ✅ |
| Désactiver un compte | — | — | — | ✅ |
| Gérer les jours fériés | — | — | ✅ | — |

### Différence entre RH et ADMIN

- **RH = rôle métier.** Il gère la vie des collaborateurs : il valide les congés de tous, saisit les absences, construit les plannings,
  maintient les jours fériés (qui servent au calcul des jours ouvrés) et crée les fiches employés.
- **ADMIN = rôle technique / sécurité.** Il gère les **comptes et les droits** : seul lui peut créer un autre administrateur et
  désactiver un compte. Il consulte le tableau de bord mais **ne valide aucune demande** et ne modifie ni absences ni plannings.
- Cette séparation applique le principe du **moindre privilège** et de la **séparation des tâches** (usuelle dans une banque) :
  la personne qui administre les accès ne peut pas approuver des congés, et la RH ne peut pas s'octroyer des droits d'administrateur.
- Le MANAGER, lui, n'agit que sur son équipe directe ; EMPLOYE n'agit que sur ses propres données.

## Choix des entités (modèle de données)

| Entité | Rôle dans le modèle | Pourquoi une entité distincte |
|---|---|---|
| **Employe** | Compte + fiche du collaborateur : matricule, identité, email, mot de passe haché, rôle, département, manager, solde de congés, actif | Un seul objet porte à la fois l'identité et l'authentification (évite une table `User` doublon). Le lien `manager` (auto-référence) définit la hiérarchie qui pilote les droits de validation. Le `solde` est stocké sur l'employé car il évolue à chaque décision. `actif` permet une **désactivation logique** : l'historique est conservé. |
| **Departement** | Direction / agence de rattachement | Référentiel partagé : évite les fautes de saisie et permet des regroupements (statistiques par département). |
| **DemandeConge** | Une demande : type, période, nb de jours ouvrés, statut, validateur, commentaire, dates | Cycle de vie propre (EN_ATTENTE → APPROUVEE / REFUSEE / ANNULEE) et **traçabilité** (qui a décidé, quand, pourquoi). Le nombre de jours est figé à la demande, donc un jour férié ajouté plus tard ne modifie pas l'historique. |
| **Absence** | Événement constaté : date, type, durée en heures, justifiée ou non | Distinct d'un congé : un congé est **demandé avant** et validé, une absence est **constatée après** (retard, absence injustifiée) et ne touche pas au solde. |
| **PlanningEntry** | Affectation d'un employé à un shift pour un jour | Une ligne par employé et par jour (contrainte d'unicité) : planning simple à lire, à modifier et à comparer aux congés. |
| **JourFerie** | Date + libellé | Table paramétrable par la RH : les fêtes religieuses changent chaque année et doivent être exclues du calcul des jours ouvrés. |

Énumérations : `Role`, `TypeConge` (indique si le type est déduit du solde : seul le congé annuel l'est), `StatutConge`,
`TypeAbsence`, `Shift` (avec horaires associés).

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
└── docs/screenshots/
```

### API REST principale (préfixe `/api`, JWT `Authorization: Bearer …`)

| Méthode | Endpoint | Accès |
|---|---|---|
| POST | `/auth/login` | public |
| GET | `/me` | connecté |
| GET | `/employes` | Manager (son équipe), RH, ADMIN |
| POST / PUT | `/employes`, `/employes/{id}` | RH, ADMIN (rôle ADMIN : ADMIN seul) |
| DELETE | `/employes/{id}` (désactivation) | ADMIN |
| POST | `/conges` | connecté |
| GET | `/conges/mes-demandes`, `/conges/calendrier`, `/conges/jours-ouvres` | connecté |
| GET | `/conges/a-traiter` | Manager, RH, ADMIN (lecture) |
| PUT | `/conges/{id}/approuver`, `/refuser` | Manager (son équipe), RH |
| PUT | `/conges/{id}/annuler` | propriétaire ou RH |
| GET / POST | `/absences`, `/absences/mes-absences` | Manager, RH (+ADMIN en lecture) / connecté |
| PUT / DELETE | `/absences/{id}/justifier`, `/absences/{id}` | Manager, RH |
| GET / POST / DELETE | `/planning` | lecture : connecté (filtrée) ; écriture : Manager, RH |
| GET | `/dashboard` | Manager, RH, ADMIN |
| GET / POST / DELETE | `/jours-feries` | lecture connecté ; écriture RH |

Erreurs : JSON `{ "message": "…" }` avec codes 400 (règle métier / validation), 401, 403, 404.

## Installation et lancement

Prérequis : **Java 21**, **Maven 3.9+**, **Node.js 20+** et npm.

### 1. Backend (port 8080)

```bash
cd backend
mvn spring-boot:run
```

La base **H2 en mémoire** est utilisée et remplie avec des données de démonstration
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
| `admin@amenbank.tn` | Administrateur (comptes et rôles) |

### Scénario de démonstration
1. Connectez-vous en **Mohamed Jlassi** → *Mes congés* → créez une demande (le nombre de jours ouvrés s'affiche).
2. Déconnectez-vous, connectez-vous en **manager.dsi** → *Validation des demandes* → approuvez.
3. Revenez en Mohamed : statut « Approuvée », solde diminué. Le congé apparaît dans le *Calendrier d'équipe*.
4. En **rh@amenbank.tn** : tableau de bord, création d'employés, jours fériés.
5. En **admin@amenbank.tn** : constate qu'il peut gérer les comptes/rôles et désactiver un compte, mais pas valider de congé.

## Tests

```bash
cd backend && mvn test          # tests d'intégration (auth, droits RH/ADMIN, cycle congé, solde, planning)
cd frontend && npx ng build     # vérifie que le front compile
```

## Sécurité (en local)

- Mots de passe hachés avec **BCrypt**, authentification **stateless JWT** (24 h), CORS limité à `http://localhost:4200`.
- Autorisations par rôle (`@PreAuthorize`) **et** contrôle de périmètre dans les services (un manager ne voit et ne valide que son équipe).
- Les données H2 sont en mémoire : elles sont recréées (jeu de démonstration) à chaque démarrage du backend.

## Pistes d'évolution
- Notifications email (nouvelle demande, décision), export PDF/Excel, congés demi-journée,
  report de solde annuel, intégration SSO/LDAP de la banque, migrations Flyway.
