# Ghaith (غيث) · dons en nature et transport solidaire

Projet Java EE : une application web (Servlets, JSP/JSTL, JPA) et un service Spring Boot indépendant de statistiques, sur la même base PostgreSQL.

Un **donateur** déclare un don (photo, adresse, téléphone). L'**administrateur** le valide et choisit l'association partenaire et le bénéficiaire. Un **bénévole** qui a un véhicule accepte la mission, photographie la récupération puis la livraison. Le **bénéficiaire** (sans compte, avec un lien secret) scanne le QR code à usage unique du bénévole pour confirmer la réception.

## Contenu du dossier

```
E:\Ghaith
├── ghaith-web/        Application A : Servlets + JSP + JPA (Tomcat 10.1, port 8080)
├── ghaith-stats/      Service B : Spring Boot, statistiques en lecture seule (port 8081)
├── postman/           Collection Postman (API /api/dons + statistiques)
├── database/          reset.sql (remettre la base à zéro)
├── scripts/           demarrer-web.ps1, demarrer-stats.ps1
└── docs/logo-kit/     Logos, favicons et couleurs Ghaith
```

## Prérequis (déjà installés sur le PC)

| Outil | Version | Emplacement |
|---|---|---|
| JDK | 17 (Temurin) | `C:\Program Files\Eclipse Adoptium\jdk-17...` |
| Maven | 3.10 | `E:\outils jee\apache-maven-3.10.0-bin\...` |
| Tomcat | 10.1.61 (jakarta.*) | `E:\outils jee\apache-tomcat-10.1.61` |
| PostgreSQL | 16 | binaires d'Odoo, base Ghaith dédiée sur le port 5433 |

## 1. La base de données

Ghaith a sa propre base PostgreSQL 16 (port **5433**, utilisateur `ghaith` / mot de passe `ghaith`), séparée de celle d'Odoo. Ses fichiers sont dans `database\pgdata`. Les scripts de lancement la démarrent automatiquement. Les tables sont créées par Hibernate au premier démarrage, puis les données de démonstration sont chargées.

## 2. Lancer l'application web

```powershell
.\scripts\demarrer-web.ps1
```

Puis ouvrir http://localhost:8080/ghaith

## 3. Lancer le service de statistiques

Dans un second terminal :

```powershell
.\scripts\demarrer-stats.ps1
```

Puis http://localhost:8081 (page d'index) ou, connecté en admin, le menu **Statistiques** de l'application web.

## Comptes de démonstration

Mots de passe de test, uniquement pour la démo.

| Email | Mot de passe | Rôle |
|---|---|---|
| admin@ghaith.tn | Admin@2026 | Administrateur |
| sarra@ghaith.tn | Ghaith@2026 | Donatrice (Tunis) |
| youssef@ghaith.tn | Ghaith@2026 | Bénévole, camionnette (Tunis) |
| amira@ghaith.tn | Ghaith@2026 | Donatrice et bénévole, voiture (Sfax) |
| mehdi@ghaith.tn | Ghaith@2026 | Bénévole, voiture (Sousse) |
| ines@ghaith.tn | Ghaith@2026 | Donatrice (Sousse) |
| karim@ghaith.tn | Ghaith@2026 | Bénévole, moto (Tunis) |

Lien secret d'un bénéficiaire (Famille Hamdi) : http://localhost:8080/ghaith/beneficiaire?t=demo-famille-hamdi-7Qm2xL9pR4vT8sK1

Remettre la base à zéro (puis redémarrer Tomcat) :

```powershell
$env:PGPASSWORD='ghaith'; & 'E:\Program Files (x86)\PostgreSQL\bin\psql.exe' -U ghaith -h localhost -p 5433 -d ghaith -f database\reset.sql
```

## Où trouver chaque exigence du cahier des charges

| Exigence | Où dans le code |
|---|---|
| ≥ 4 entités JPA liées | `ghaith-web/src/main/java/tn/ghaith/model` : 9 entités (Utilisateur, Don, Photo, Vehicule, Mission, Beneficiaire, AssociationPartenaire, Notification, Historique) |
| ≥ 3 requêtes JPQL paramétrées dont une jointure | `dao/DonDao.java` (`parStatut`, `parDonateur`, `parAssociation` avec `JOIN`, `parTokenBeneficiaire`), `dao/MissionDao.java` (`parTransporteur` avec `JOIN FETCH`) |
| ≥ 3 servlets | `web/` : 12 servlets (Accueil, Connexion, Inscription, Don, Mission, Admin, Profil, Notification, Photo, Confirmation, Beneficiaire, DonApi) |
| JSP + JSTL | `src/main/webapp/WEB-INF/jsp` (pages cachées dans WEB-INF : on passe toujours par une servlet) |
| Filtre d'authentification, 2 profils | `web/filter/AuthFilter.java` (pages, `/admin/*` réservé à ADMIN), `web/filter/ApiAuthFilter.java` (API, HTTP Basic) |
| Ressource REST complète `/api/dons` | `web/api/DonApiServlet.java` : GET liste, GET /{id}, POST, PUT /{id}, DELETE /{id}, JSON avec Jackson |
| Collection Postman | `postman/Ghaith.postman_collection.json` (11 requêtes avec tests automatiques) |
| Service Spring Boot indépendant, même base | `ghaith-stats/` : dons par statut, top bénévoles, livrés par association et par mois, résumé |
| Règles métier | `service/DonService.java` + `model/StatutDon.java` (transitions autorisées) |
| Sécurité | mots de passe PBKDF2 salés (`PasswordUtil`), jeton CSRF sur chaque formulaire, nouvelle session à la connexion, requêtes paramétrées, `c:out` contre le XSS, liens secrets et QR codes aléatoires de 256 bits |

## Cycle de vie d'un don

```
PROPOSÉ ──► VALIDÉ ──► AFFECTÉ ──► RÉCUPÉRÉ ──► LIVRÉ ──► CONFIRMÉ
   │           │          │                       │
   ▼           ▼          └──► VALIDÉ             ▼
 REFUSÉ     EXPIRÉ       (abandon)              LITIGE ──► CONFIRMÉ (admin)
   └──► EXPIRÉ
```

Seule la méthode `DonService.changerStatut` modifie un statut : elle vérifie que la transition est autorisée et écrit une ligne dans l'historique.
