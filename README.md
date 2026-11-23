# Incident Desk

Application de déclaration et de suivi des incidents informatiques pour le module **Sécurité des systèmes distribués** à l’ENSET Mohammedia. Une déclaration passe de l’employé au technicien par l’intermédiaire d’un administrateur. Chaque changement de statut laisse une trace consultable par le déclarant.

## Démarrer la démonstration

Prérequis : **JDK 21**, **Maven 3.9+**, **Node.js 22.12+** et npm. La première installation télécharge les dépendances. Depuis la racine du dépôt, sous Linux ou macOS avec Bash, exécuter :

```bash
./scripts/demo.sh
```

Ouvrir **http://localhost:5173**. L’API écoute sur **127.0.0.1:8080**. Si ce port répond déjà, le lanceur choisit **18081** et affiche l’adresse à utiliser dans Postman. Le script lance les deux processus et les arrête avec `Ctrl+C`. Après un changement de code Java, reconstruire le JAR avec `mvn package` depuis `backend/` avant de relancer. Après une modification des dépendances React, exécuter `npm ci` depuis `frontend/`.

### Démarrage séparé

**Terminal du backend**

```bash
cd backend
mvn package
java -jar target/incident-desk-1.0.0.jar --spring.profiles.active=demo
```

**Terminal du frontend**

```bash
cd frontend
npm ci
npm run dev
```

Le profil `demo` crée les comptes ci-dessous au premier démarrage. Le lanceur utilise une base dédiée nommée `demo`. Les incidents sont conservés dans `backend/data/` quand l’API est lancée depuis `backend/`. La console locale est accessible à **http://localhost:8080/h2-console/** en profil `demo` (adapter le port si 18081 est affiché), avec l’URL JDBC `jdbc:h2:file:./data/demo` via le lanceur ou `jdbc:h2:file:./data/incidents` au démarrage séparé, l’utilisateur `sa` et le mot de passe vide par défaut. Le profil standard désactive la console et la création des comptes de démonstration.

| Compte de démonstration | Rôle | Opérations à essayer |
| --- | --- | --- |
| `salma@demo.test` | EMPLOYEE | Déclarer deux incidents et suivre leur historique |
| `yanis@demo.test` | EMPLOYEE | Déclarer un incident distinct pour vérifier le cloisonnement |
| `lina@demo.test` | TECHNICIAN | Prendre en charge un incident affecté, le résoudre et ajouter une note |
| `admin@demo.test` | ADMIN | Affecter les dossiers, consulter les indicateurs et gérer les accès |

Mot de passe commun aux **quatre comptes de démonstration** : `Atelier-2026!`. Toute inscription publique crée un employé. Les inscriptions, changements d’adresse et modifications de mot de passe sont validés côté serveur.

## Organisation

| Chemin | Contenu |
| --- | --- |
| `backend/` | API Spring Boot, Spring Security, JPA, H2 et tests d’intégration |
| `frontend/` | Application React, routes par rôle, client Axios et feuilles de style |
| `postman/` | Collection Postman v2.1 avec scénario métier et neuf contrôles |
| `scripts/` | Lancement de la démonstration et de la recette isolée |
| `docs/diagrammes/` | Diagrammes d’architecture et d’entités au format vectoriel |
| `docs/captures/` | Captures utilisées comme pièces de vérification |
| `docs/rapport/` | Rapport PDF et source LaTeX |

## Principaux endpoints

Les corps de requête, les variables et les assertions complètes figurent dans la [collection Postman](postman/IncidentDesk.postman_collection.json). Les réponses d’erreur incluent `status` et `message`. Les erreurs de validation ajoutent `fields`.

| Méthode | Chemin | Autorisation ou fonction |
| --- | --- | --- |
| POST | `/auth/register`, `/auth/login` | Inscription et connexion publiques |
| GET, PUT | `/api/profile` | Lire ou modifier son nom et son e-mail |
| PUT | `/api/profile/password` | Changer son mot de passe avec confirmation et vérification de l’ancien |
| POST | `/api/incidents` | EMPLOYEE, déclarer |
| GET | `/api/incidents/my` | EMPLOYEE, ses propres déclarations |
| GET | `/api/incidents/assigned` | TECHNICIAN, ses affectations |
| GET | `/api/incidents` | ADMIN, tous les incidents |
| GET | `/api/incidents/{id}` | Propriétaire, technicien affecté ou ADMIN |
| PUT | `/api/incidents/{id}/assign/{technicianId}` | ADMIN, affecter un technicien actif |
| PUT | `/api/incidents/{id}/status` | Technicien affecté ou ADMIN |
| POST | `/api/incidents/{id}/comments` | Technicien affecté, ajouter une note |
| GET | `/api/admin/users`, `/api/admin/statistics` | ADMIN, comptes et indicateurs |
| PUT | `/api/admin/users/{id}/enable`, `/api/admin/users/{id}/disable` | ADMIN, changer l’accès d’un compte |

Exemple de déclaration : `{"title":"Coupures réseau","description":"Deux postes de B12 sont déconnectés.","category":"NETWORK","priority":"HIGH"}`. Une mise à jour de statut reçoit `{"status":"IN_PROGRESS"}`. Une note reçoit `{"body":"Cordon remplacé."}`.

## Règles de suivi

Le JWT signé contient l’e-mail dans `sub`, le rôle, l’identifiant utilisateur, une version de sécurité, `iat` et `exp`. Le filtre relit le compte à chaque requête protégée. La désactivation, le changement d’e-mail ou de mot de passe invalident les anciens jetons. Une modification de profil réussie renvoie un JWT à jour. Un changement de mot de passe impose une nouvelle connexion.

L’affectation renseigne le technicien et écrit un événement. Le dossier peut ainsi rester `OPEN` jusqu’au début de l’intervention, conformément au scénario du devoir. Le technicien peut également utiliser l’état intermédiaire `ASSIGNED`. Les deux parcours convergent sur `IN_PROGRESS → RESOLVED → CLOSED`. La clôture interdit les nouvelles modifications du dossier. La note reste possible à l’état `RESOLVED`.

Le tableau de bord de l’employé affiche son total, les ouverts, les traitements en cours, les résolus ou clôturés et les dernières déclarations. Le technicien voit ses affectations, leurs priorités critiques, les dossiers en cours et les résolus. L’administrateur dispose des comptes par rôle et des compteurs globaux d’incidents. L’accès direct à une fiche est vérifié au niveau du service.

## Vérifier et présenter

```bash
(cd backend && mvn test)
(cd frontend && npm run build)
./scripts/recette.sh
```

La troisième commande nécessite le **Postman CLI**. Elle démarre un serveur de recette sur **18080** avec H2 en mémoire. Elle exécute les quatre dossiers de la collection, attend l’expiration d’un jeton d’une minute et produit `postman/results/postman.html` et `postman/results/postman.txt`. Le compte Postman en ligne est facultatif pour cette exécution locale. Les résultats bruts peuvent contenir les données des requêtes et sont exclus de Git. Pour utiliser l’application Postman, importer le fichier JSON, régler `baseUrl` sur l’adresse affichée par le lanceur et lancer toute la collection dans l’ordre. Avec le JWT par défaut de cinq minutes, prévoir un délai de script supérieur à 305 secondes pour la dernière requête.

Pour la présentation orale, suivre le [parcours de démonstration](docs/demonstration.md). Le [rapport](docs/rapport/Rapport_Incident_Desk.pdf) présente les choix de conception et les résultats observés.

## Configuration

| Variable | Valeur par défaut | Usage |
| --- | --- | --- |
| `JWT_SECRET` | Clé aléatoire au démarrage | Fournir une clé Base64 de 32 octets ou plus pour conserver les jetons entre redémarrages |
| `JWT_TTL_SECONDS` | `300` | Durée de vie de l’access token |
| `FRONTEND_ORIGIN` | `http://localhost:5173` | Origine CORS exacte |
| `VITE_API_URL` | `http://localhost:8080` | Adresse de l’API pour React |
| `SERVER_PORT` / `SERVER_ADDRESS` | `8080` / `127.0.0.1` | Écoute de l’API |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | H2 fichier, `sa`, vide | Paramètres JDBC |

Le JWT est stocké dans `sessionStorage`. Un `401` sur une requête protégée supprime la session courante et ramène au formulaire de connexion. Le renouvellement par refresh token, facultatif dans le sujet, est discuté dans le rapport. La déconnexion efface le jeton du navigateur. Une copie déjà émise reste utilisable jusqu’à son expiration ou à son invalidation côté compte.

## Pièces de vérification

- [Bilan HTML de Postman](docs/captures/bilan-postman.html) et [sortie du runner](docs/captures/recette-postman.txt).
- [Tableau de bord](docs/captures/interface-tableau.html) et [fiche résolue](docs/captures/interface-fiche.html) en lecture seule, rendus avec les composants React et les réponses de la recette. Ouvrir ces fichiers dans un navigateur pour voir leur mise en page.
- La collection contient dix **exemples de réponses réelles** directement consultables dans Postman Desktop, dont les neuf contrôles de sécurité.
