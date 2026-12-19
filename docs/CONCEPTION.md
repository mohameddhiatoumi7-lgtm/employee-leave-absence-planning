# Conception détaillée

Ce document complète le README avec les choix de modélisation, la séparation des rôles et la liste des endpoints.

## Modèle de données

| Entité | Rôle | Justification |
|---|---|---|
| **Employe** | Fiche collaborateur et compte de connexion | Identité et authentification dans une seule entité. Le lien `manager` (auto-référence) définit la hiérarchie qui pilote les droits de validation. Le solde est stocké ici car il évolue à chaque décision. `actif` permet une désactivation logique qui conserve l'historique. |
| **Departement** | Direction ou agence de rattachement | Référentiel partagé : évite les fautes de saisie et permet les regroupements. |
| **DemandeConge** | Demande de congé | Cycle de vie explicite (EN_ATTENTE → APPROUVEE / REFUSEE / ANNULEE) et traçabilité (validateur, date, commentaire). Le nombre de jours ouvrés est figé à la demande : un jour férié ajouté plus tard ne modifie pas l'historique. |
| **Absence** | Événement constaté | Distincte du congé : le congé est demandé et validé à l'avance, l'absence est constatée après coup (retard, absence injustifiée) et ne touche pas au solde. |
| **PlanningEntry** | Affectation d'un employé à un shift pour un jour | Une ligne par employé et par jour (contrainte d'unicité). |
| **JourFerie** | Jour férié paramétrable | Les fêtes religieuses changent chaque année : la RH les saisit, elles sont exclues du décompte. |

Énumérations : `Role`, `TypeConge` (seul le congé annuel est déduit du solde), `StatutConge`, `TypeAbsence`, `Shift`.

## Séparation des rôles RH et ADMIN

- **RH : rôle métier.** Valide les congés de tous, saisit les absences, construit les plannings, gère les jours fériés, crée les fiches employés.
- **ADMIN : rôle technique.** Gère les comptes et les rôles. Seul il peut attribuer ou modifier le rôle ADMIN et désactiver un compte. Il consulte le tableau de bord mais ne valide aucune demande et ne modifie ni absences ni plannings.

Cette séparation applique le moindre privilège : celui qui administre les accès ne peut pas approuver des congés, et la RH ne peut pas s'octroyer des droits d'administrateur.

## Matrice des droits complète

| Action | EMPLOYE | MANAGER | RH | ADMIN |
|---|:-:|:-:|:-:|:-:|
| Demander, annuler ses congés ; voir son planning et ses absences | ✅ | ✅ | ✅ | ✅ |
| Calendrier d'équipe | ✅ | ✅ | ✅ | ✅ |
| Valider / refuser les congés | — | son équipe | tous | — |
| Saisir absences, affecter le planning | — | son équipe | tous | — |
| Tableau de bord (lecture) | — | ✅ | ✅ | ✅ |
| Créer / modifier un employé (rôles EMPLOYE, MANAGER, RH) | — | — | ✅ | ✅ |
| Attribuer ou modifier le rôle ADMIN | — | — | — | ✅ |
| Désactiver un compte | — | — | — | ✅ |
| Gérer les jours fériés | — | — | ✅ | — |

## API REST (préfixe `/api`, JWT `Authorization: Bearer …`)

| Méthode | Endpoint | Accès |
|---|---|---|
| POST | `/auth/login` | public |
| GET | `/me` | connecté |
| GET | `/employes` | Manager (son équipe), RH, ADMIN |
| POST / PUT | `/employes`, `/employes/{id}` | RH, ADMIN (rôle ADMIN : ADMIN seul) |
| DELETE | `/employes/{id}` (désactivation) | ADMIN |
| POST | `/conges` | connecté |
| GET | `/conges/mes-demandes`, `/conges/calendrier`, `/conges/jours-ouvres` | connecté |
| GET | `/conges/a-traiter` | Manager, RH, ADMIN |
| PUT | `/conges/{id}/approuver`, `/conges/{id}/refuser` | Manager (son équipe), RH |
| PUT | `/conges/{id}/annuler` | propriétaire ou RH |
| GET / POST | `/absences`, `/absences/mes-absences` | Manager, RH / connecté |
| PUT / DELETE | `/absences/{id}/justifier`, `/absences/{id}` | Manager, RH |
| GET / POST / DELETE | `/planning` | lecture : connecté (filtrée) ; écriture : Manager, RH |
| GET | `/dashboard` | Manager, RH, ADMIN |
| GET / POST / DELETE | `/jours-feries` | lecture : connecté ; écriture : RH |

Erreurs : JSON `{ "message": "…" }` avec codes 400, 401, 403, 404.

## Inscription et premier administrateur

- L'inscription (`POST /api/auth/register`) crée toujours un compte **EMPLOYE**, sans manager, avec un solde de 30 jours.
- Sur une base vierge (aucun ADMIN), le **premier compte inscrit** reçoit le rôle **ADMIN**. C'est le seul moyen d'amorcer
  l'organisation sans compte pré-enregistré : l'administrateur attribue ensuite les rôles RH et les managers.
- Aucun compte de démonstration n'est créé. Seuls les jours fériés tunisiens fixes sont chargés au démarrage (`app.seed-jours-feries`).
- Le mot de passe doit comporter au moins 8 caractères.
