# Gestion des congés, absences et plannings

Application web de gestion des ressources humaines : inscription et connexion, demandes et validation de congés,
suivi des absences, plannings hebdomadaires d'équipe, calendrier partagé et tableau de bord.

> Projet local. Aucune donnée d'employé n'est fournie : chacun crée son compte et l'application se remplit au fil de l'usage.

## Stack

- **Backend** : Spring Boot 3.3, Java 21, Spring Security (JWT), Spring Data JPA, base H2 en mémoire
- **Frontend** : Angular 18 (composants standalone, signals, chargement différé des pages)

## Fonctionnalités

**Compte** : inscription en libre-service, connexion sécurisée (mot de passe haché, jeton JWT valable 24 h).

**Congés** : demande avec calcul automatique des jours ouvrés (week-ends et jours fériés exclus),
contrôle du solde et des chevauchements, validation par le manager ou la RH avec commentaire, annulation avec restitution du solde.

**Absences** : enregistrement par le manager ou la RH (retard, maladie, mission, formation…), justification, historique personnel.

**Plannings** : grille hebdomadaire par employé (matin, après-midi, journée, télétravail, repos).
Les règles métier empêchent d'affecter un collaborateur en congé approuvé ou de planifier un dimanche travaillé.

**Pilotage** : calendrier d'équipe mensuel, tableau de bord (effectif, demandes en attente, absents du jour, solde moyen),
gestion des employés et des jours fériés.

## Aperçu

| Inscription | Demande de congé | Validation manager |
|---|---|---|
| ![inscription](docs/screenshots/00-inscription.png) | ![congés](docs/screenshots/02-mes-conges.png) | ![validation](docs/screenshots/03-validation.png) |

| Planning manager | Tableau de bord RH | Calendrier d'équipe |
|---|---|---|
| ![planning](docs/screenshots/04-planning-manager.png) | ![tableau de bord](docs/screenshots/06-dashboard.png) | ![calendrier](docs/screenshots/07-calendrier.png) |

## Rôles

| Rôle | Périmètre principal | Comment on l'obtient |
|---|---|---|
| **Employé** | Ses congés, ses absences, son planning | Par défaut à l'inscription |
| **Manager** | Validation et planning de son équipe directe | Attribué par un administrateur ou la RH |
| **RH** | Validation de tous les congés, absences, plannings, employés, jours fériés | Attribué par un administrateur |
| **Administrateur** | Comptes, rôles et désactivations ; aucune validation métier | Premier compte inscrit sur une base vierge, puis attribué par un administrateur |

La séparation RH / administrateur, la matrice complète des droits et les choix de modélisation sont détaillés dans [docs/CONCEPTION.md](docs/CONCEPTION.md).

## Démarrage

Prérequis : Java 21, Maven 3.9+, Node.js 20+.

**1. Backend** (port 8080)

```bash
cd backend
mvn spring-boot:run
```

**2. Frontend** (port 4200)

```bash
cd frontend
npm install
npm start
```

Ouvrir http://localhost:4200, puis cliquer sur **Créer un compte**.

### Premier démarrage : mise en place de l'organisation

Comme il n'existe aucun compte par défaut, le flux est le suivant :

1. **Le premier compte inscrit devient administrateur.** Il sert à mettre en place l'organisation.
2. Les autres personnes s'inscrivent elles-mêmes et deviennent employés, sans manager.
3. L'administrateur (ou la RH) ouvre **Employés → Modifier** pour attribuer un rôle (RH, manager) et un manager à chaque employé.
4. Les managers peuvent alors valider les demandes de leur équipe, et la RH saisit les jours fériés et les absences.

Les données sont recréées à chaque redémarrage du backend (base H2 en mémoire) : chaque lancement repart d'une base vierge, avec seulement les jours fériés tunisiens chargés.

## Structure du dépôt

```
backend/     API REST Spring Boot (modèle, services, contrôleurs, sécurité)
frontend/    Application Angular (pages, services, guards)
docs/        Captures d'écran et conception détaillée
```

## Tests

```bash
cd backend && mvn test      # tests d'intégration : inscription, connexion, droits, cycle de congé, solde, planning
cd frontend && npx ng build # vérification de compilation
```

## Limites connues

- Base de données en mémoire : pas de persistance entre deux redémarrages.
- Pas d'envoi d'emails ni de réinitialisation de mot de passe.
- Une seule instance, pas de gestion multi-agences au-delà du champ département.
