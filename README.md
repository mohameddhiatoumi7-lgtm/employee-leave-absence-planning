# Gestion des congés, absences et plannings

Application web de gestion des ressources humaines : demandes et validation de congés, suivi des absences,
plannings hebdomadaires d'équipe, calendrier partagé et tableau de bord.

> Projet local, conçu comme démonstration fonctionnelle. Les données sont fictives.

## Stack

- **Backend** : Spring Boot 3.3, Java 21, Spring Security (JWT), Spring Data JPA, base H2 en mémoire
- **Frontend** : Angular 18 (composants standalone, signals, chargement différé des pages)

## Fonctionnalités

**Congés** : demande avec calcul automatique des jours ouvrés (week-ends et jours fériés exclus),
contrôle du solde et des chevauchements, validation par le manager ou la RH avec commentaire, annulation avec restitution du solde.

**Absences** : enregistrement par le manager ou la RH (retard, maladie, mission, formation…), justification, historique personnel.

**Plannings** : grille hebdomadaire par employé (matin, après-midi, journée, télétravail, repos).
Les règles métier empêchent d'affecter un collaborateur en congé approuvé ou de planifier un dimanche travaillé.

**Pilotage** : calendrier d'équipe mensuel, tableau de bord (effectif, demandes en attente, absents du jour, solde moyen),
gestion des employés et des jours fériés.

## Aperçu

| Connexion | Demande de congé | Validation manager |
|---|---|---|
| ![connexion](docs/screenshots/01-login.png) | ![congés](docs/screenshots/02-mes-conges.png) | ![validation](docs/screenshots/03-validation.png) |

| Planning manager | Tableau de bord RH | Calendrier d'équipe |
|---|---|---|
| ![planning](docs/screenshots/04-planning-manager.png) | ![tableau de bord](docs/screenshots/06-dashboard.png) | ![calendrier](docs/screenshots/07-calendrier.png) |

## Rôles

| Rôle | Périmètre principal |
|---|---|
| **Employé** | Ses congés, ses absences, son planning |
| **Manager** | Validation et planning de son équipe directe |
| **RH** | Validation de tous les congés, absences, plannings, employés, jours fériés |
| **Administrateur** | Comptes, rôles et désactivations ; aucune validation métier |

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

Ouvrir http://localhost:4200.

### Comptes de démonstration

Mot de passe commun : `amenbank`

| Identifiant | Profil |
|---|---|
| `employe1@demo.test` | Employé |
| `manager1@demo.test` | Manager |
| `rh@demo.test` | Ressources humaines |
| `admin@demo.test` | Administrateur |

### Parcours suggéré

1. Connexion employé : créer une demande de congé et vérifier le nombre de jours ouvrés affiché.
2. Connexion manager : valider la demande depuis « Validation des demandes ».
3. Connexion employé : constater le statut mis à jour et le solde débité.
4. Connexion RH : consulter le tableau de bord et le calendrier d'équipe.

## Structure du dépôt

```
backend/     API REST Spring Boot (modèle, services, contrôleurs, sécurité)
frontend/    Application Angular (pages, services, guards)
docs/        Captures d'écran et conception détaillée
```

## Tests

```bash
cd backend && mvn test      # tests d'intégration : authentification, droits, cycle de congé, solde, planning
cd frontend && npx ng build # vérification de compilation
```

## Notes

- Les données sont recréées à chaque démarrage du backend (base H2 en mémoire).
- Le mot de passe de démonstration est volontairement simple : il ne doit pas être réutilisé hors de ce projet.
