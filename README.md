# Ghaith (غيث) · dons en nature et transport solidaire

Projet Java EE : une application web (Servlets, JSP/JSTL, JPA, services REST JAX-RS) et un service Spring Boot indépendant de statistiques, sur la même base PostgreSQL.

Un **donateur** déclare un don (photo, poids en kg, gouvernorat, adresse, téléphone). L'**administrateur** le valide et choisit l'association partenaire. Tous les comptes voient les dons disponibles en Tunisie, avec un filtre par gouvernorat. Une personne qui en a besoin, de n'importe quel gouvernorat, le **demande** depuis son compte, en expliquant pourquoi ; l'administrateur vérifie avec l'association et accepte une seule demande : cette personne devient le **bénéficiaire**. L'administrateur peut aussi donner le don directement à l'**association**, qui le distribue elle-même. Un **bénévole** du **gouvernorat du donateur**, qui voit la ville de livraison et dont le véhicule peut porter le poids du don, accepte la mission, photographie la récupération puis la livraison.

Le bénéficiaire est le seul à voir le **code de livraison** (6 chiffres et QR code, à usage unique). Il le montre au bénévole quand il a le don, et le bénévole le saisit ou le scanne : la livraison est confirmée. Le bénévole ne peut donc pas confirmer seul. Si le bénéficiaire signale « Non reçu », le bénévole est **suspendu** jusqu'à la décision de l'administrateur.

Une famille qui n'a pas de compte peut être ajoutée par l'administrateur. Elle, comme l'association, suit ses dons et trouve son code avec un **lien secret**.

## Contenu du dépôt

```
ghaith/
├── ghaith-web/        Application web : tout le code Java (entités, DAO, services, servlets, API REST) et la première interface
├── ghaith-web-v2/     Deuxième interface (JSP, CSS, JS), même code Java que ghaith-web
├── ghaith-web-v3/     Interface actuelle, même code Java que ghaith-web : c'est la version à lancer
├── ghaith-stats/      Service indépendant : Spring Boot, statistiques en lecture seule (port 8081)
├── postman/           Collection Postman (API /api/dons + statistiques)
├── database/          reset.sql (remettre la base à zéro)
├── scripts/           Lancement sous Windows et test de l'API en ligne de commande
└── docs/              Captures d'écran, logos, crédits des photos
```

Captures de toutes les pages, sur ordinateur et sur mobile : [docs/captures-v3](docs/captures-v3).

![Page d'accueil](docs/captures-v3/bureau-01-accueil.jpg)

## Prérequis

| Outil | Version |
|---|---|
| JDK | 17 |
| Maven | 3.9 ou plus |
| Tomcat | 10.1 (paquets `jakarta.*`) |
| PostgreSQL | 16 |

## Installation sur n'importe quel PC

### 1. La base de données

Créer un utilisateur et une base vides. Les tables sont créées par Hibernate au premier démarrage, puis les données de démonstration sont chargées.

```sql
CREATE USER ghaith WITH PASSWORD 'ghaith';
CREATE DATABASE ghaith OWNER ghaith;
```

Par défaut, l'application cherche la base sur `localhost:5433`. Pour une autre adresse (PostgreSQL écoute d'habitude sur 5432), définir ces variables d'environnement avant de lancer Tomcat et le service de statistiques :

| Variable | Exemple |
|---|---|
| `GHAITH_DB_URL` | `jdbc:postgresql://localhost:5432/ghaith` |
| `GHAITH_DB_USER` | `ghaith` |
| `GHAITH_DB_PASSWORD` | `ghaith` |
| `GHAITH_STATS_URL` | `http://localhost:8081` |

### 2. L'application web

```
cd ghaith-web-v3
mvn clean package
```

Copier `target/ghaith-v3.war` dans le dossier `webapps` de Tomcat, démarrer Tomcat, puis ouvrir http://localhost:8080/ghaith-v3

### 3. Le service de statistiques

```
cd ghaith-stats
mvn spring-boot:run
```

Puis http://localhost:8081, ou le menu **Statistiques** de l'application web, connecté en administrateur.

### Scripts du PC de développement

`scripts/demarrer-web-v3.ps1` et `scripts/demarrer-stats.ps1` font tout cela d'un coup, avec les chemins du PC de développement (Tomcat et PostgreSQL sous `E:\`, base dédiée dans `database/pgdata`). Sur un autre PC, adapter les chemins ou suivre les étapes ci-dessus.

## Comptes de démonstration

Mots de passe de test, uniquement pour la démo.

| Email | Mot de passe | Rôle |
|---|---|---|
| admin@ghaith.tn | Admin@2026 | Administrateur |
| sarra@ghaith.tn | Ghaith@2026 | Donatrice (Tunis) |
| youssef@ghaith.tn | Ghaith@2026 | Bénévole, camionnette 1000 kg (Tunis) |
| karim@ghaith.tn | Ghaith@2026 | Bénévole, moto 30 kg (Tunis) |
| amira@ghaith.tn | Ghaith@2026 | Donatrice et bénévole, voiture 250 kg (Sfax) |
| walid@ghaith.tn | Ghaith@2026 | Bénévole, camionnette 1200 kg (Sfax) |
| ines@ghaith.tn | Ghaith@2026 | Donatrice (Sousse) |
| salma@ghaith.tn | Ghaith@2026 | Bénéficiaire (Tunis) : elle a le code de la « Machine à laver » |
| nadia@ghaith.tn | Ghaith@2026 | Elle demande les « Vêtements femme » (Sousse), l'admin doit répondre |
| mehdi@ghaith.tn | Ghaith@2026 | Bénévole, voiture 350 kg (Sousse), **suspendu** (litige « Déambulateur » à résoudre par l'admin) |

Les mots de passe sont stockés hachés avec BCrypt (`$2a$12$...`).

Liens secrets de bénéficiaires (accès sans compte) :
- Famille Hamdi, la même que le compte de Salma (reçoit la « Machine à laver », livrée, à confirmer) : http://localhost:8080/ghaith-v3/beneficiaire?t=demo-famille-hamdi-7Qm2xL9pR4vT8sK1
- Foyer d'El Omrane : http://localhost:8080/ghaith-v3/beneficiaire?t=demo-foyer-el-omrane-3Hc6nW1yZ5bJ2dF0

Tester l'API sans Postman (Node, rien à installer ; base fraîchement remise à zéro) :

```powershell
node scripts\tester-postman.js http://localhost:8080/ghaith-v3 http://localhost:8081
```

Avec Postman, donner à la variable `baseUrl` de la collection la valeur `http://localhost:8080/ghaith-v3`.

Tests unitaires (validation des saisies, BCrypt, codes de livraison, attribution d'un don) :

```powershell
cd ghaith-web; mvn test
```

Remettre la base à zéro, puis redémarrer Tomcat pour recharger les données de démonstration (adapter le port) :

```
psql -U ghaith -h localhost -p 5433 -d ghaith -f database/reset.sql
```

## Où trouver chaque exigence du cahier des charges

| Exigence | Où dans le code |
|---|---|
| ≥ 4 entités JPA liées | `ghaith-web/src/main/java/tn/ghaith/model` : 10 entités (Utilisateur, Don, Photo, Vehicule, Mission, Demande, Beneficiaire, AssociationPartenaire, Notification, Historique) |
| ≥ 3 requêtes JPQL paramétrées dont une jointure | `dao/DonDao.java` (`parStatut`, `parDonateur`, `parAssociation` avec `JOIN`, `parTokenBeneficiaire`), `dao/MissionDao.java` (`parTransporteur` avec `JOIN FETCH`) |
| ≥ 3 servlets | `web/` : 13 servlets (Accueil, Connexion, Déconnexion, Inscription, Don, Demande, Mission, Admin, Profil, Notification, Photo, Confirmation, Beneficiaire) |
| JSP + JSTL | `src/main/webapp/WEB-INF/jsp` (pages cachées dans WEB-INF : on passe toujours par une servlet) |
| Filtre d'authentification, 2 profils | `web/filter/AuthFilter.java` (pages, `/admin/*` réservé à ADMIN), `web/filter/ApiAuthFilter.java` (API, HTTP Basic) |
| Services REST **JAX-RS** `/api/dons` | Jersey 3.1 : `web/api/ApiRest.java` (`@ApplicationPath("/api")`), `web/api/DonRessource.java` (`@Path("/dons")` : GET liste ?statut=&gouvernorat=, GET /{id}, POST → 201 + Location, PUT /{id}, DELETE /{id} → 204, POST /{id}/mission), JSON avec Jackson (`JacksonConfig`, `DonDto`), erreurs JSON 400/401/403/404/409 via `MetierExceptionMapper` et `ErreurApiMapper` |
| Collection Postman | `postman/Ghaith.postman_collection.json` (17 requêtes API + 4 statistiques, tests automatiques) ; `scripts/tester-postman.js` l'exécute sans Postman |
| Transactions | `dao/JpaUtil.tx(...)` (commit / rollback), une transaction par méthode de `DonService` |
| Concurrence | `DonService.accepterMission` : verrou pessimiste `refresh(don, PESSIMISTIC_WRITE)` (SELECT … FOR UPDATE) puis revérification du statut ; `@Version` sur `Don` (verrou optimiste) → 409 si deux acceptations simultanées |
| Service Spring Boot indépendant, même base | `ghaith-stats/` : dons par statut, top bénévoles, livrés par association et par mois, résumé |
| Règles métier | `service/DonService.java` + `model/StatutDon.java` (transitions autorisées) ; zone = gouvernorat (`model/Gouvernorat`, 24 valeurs, `DonDao.disponiblesPour` + `accepterMission`) ; poids du don ≤ capacité du véhicule (`DonService.peutPorter`) ; plaque tunisienne `123 TU 4567` unique (`Validation.immatriculation`) ; demande d'un don, une seule acceptée (`DemandeService`, `DonService.attribuer`) ; code de livraison visible seulement par le bénéficiaire, saisi par le bénévole, bloqué après 5 erreurs (`Mission.codeCourt`, `DonService.confirmerParCode`) ; suspension du transporteur en cas de litige (`Utilisateur.suspendu`, `DonService.ouvrirLitige` / `resoudreLitige`) |
| Sécurité | mots de passe **BCrypt** (jBCrypt, coût 12, `PasswordUtil`), jeton CSRF sur chaque formulaire, nouvelle session à la connexion, requêtes paramétrées, `c:out` contre le XSS, liens secrets et QR codes aléatoires de 256 bits, code de livraison accepté seulement depuis le compte du bénévole de la mission, 5 essais au maximum |

## Cycle de vie d'un don

```
PROPOSÉ ──► VALIDÉ ──► AFFECTÉ ──► RÉCUPÉRÉ ──► LIVRÉ ──► CONFIRMÉ
   │           │          │                       │
   ▼           ▼          └──► VALIDÉ             ▼
 REFUSÉ     EXPIRÉ       (abandon)              LITIGE ──► CONFIRMÉ (admin)
   └──► EXPIRÉ
```

Seule la méthode `DonService.changerStatut` modifie un statut : elle vérifie que la transition est autorisée et écrit une ligne dans l'historique.

Passage en LITIGE (« Non reçu ») : le transporteur est suspendu (`suspendu = true`), l'admin et le transporteur reçoivent une notification. Quand l'admin clôt le litige, la suspension est levée (s'il n'a pas d'autre litige ouvert).
