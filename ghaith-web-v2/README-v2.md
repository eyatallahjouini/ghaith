# Ghaith v2 · nouvelle interface animée

La **version 1** (`ghaith-web/`) n'a pas été modifiée. Ce dossier contient uniquement la **nouvelle couche vue** :
le code Java (entités, DAO, services, servlets, filtres) est repris tel quel depuis `../ghaith-web/src/main/java`
grâce au plugin `build-helper-maven-plugin` (voir `pom.xml`). Une correction dans le Java profite donc aux deux versions.

| | v1 | v2 |
|---|---|---|
| Dossier | `ghaith-web/` | `ghaith-web-v2/` |
| WAR | `ghaith.war` | `ghaith-v2.war` |
| URL | http://localhost:8080/ghaith | http://localhost:8080/ghaith-v2 |
| Base | PostgreSQL 5433 | la même |

Lancer : `.\scripts\demarrer-web-v2.ps1` (les deux versions peuvent tourner en même temps dans le même Tomcat).

## Ce qui change

- **Barre latérale à droite, animée** : indicateur qui glisse vers le lien actif et suit la souris, repliable
  (mémorisé), info-bulles en mode replié, entrée en cascade, pluie animée en bas, tiroir glissant sur mobile.
- **Icônes animées** (SVG maison, `WEB-INF/jspf/icones.jspf`) : tracé redessiné, cloche qui sonne quand il y a
  des notifications, camion qui roule, barres qui poussent, cœur qui bat. Plus légères que Lottie, sans librairie.
- **Vidéo de fond** « pluie sur le lagon » (`assets/video/`, 95 Ko en WebM, boucle de 10 s générée aux couleurs
  de la marque) sur l'accueil, la connexion et l'inscription.
- **Accueil** : titre qui apparaît mot par mot, scène animée (camion qui suit la route vers le bénéficiaire),
  compteurs qui s'incrémentent, ligne du parcours qui se dessine au défilement, gouttes qui tombent.
- **Micro-interactions** : reflet + onde au clic sur les boutons, cartes de don inclinées en 3D au survol,
  toasts qui glissent avec minuteur, aperçu des photos avant envoi, afficher/masquer le mot de passe,
  frise d'avancement du don qui se remplit, coche + confettis à la confirmation, QR code avec ligne de scan.
- **Transitions entre pages** (View Transitions API, Chrome/Edge) : le contenu glisse, la barre reste fixe.
- **9 couleurs de statut** du dossier projet (`.badge.s-PROPOSE` … `.s-EXPIRE`), point qui pulse pour les
  statuts « en mouvement » (Affecté, Récupéré, Litige).
- Page de connexion avec **comptes de démo** en un clic.

## Accessibilité

- `prefers-reduced-motion` : toutes les animations sont coupées, la vidéo est masquée, le contenu s'affiche directement.
- Texte foncé `#2B3A42` sur tous les boutons (jamais de blanc sur le teal clair), focus visible, lien
  « Aller au contenu », `aria-current` sur le lien actif, `aria-live` pour les messages.
- Sans JavaScript, tout reste lisible (les animations d'apparition ne s'appliquent que si JS est actif).

## Fichiers

```
ghaith-web-v2/
├── pom.xml                         reprend le Java de ../ghaith-web
└── src/main/webapp/
    ├── assets/css/ghaith-v2.css    design system (jetons, composants, animations)
    ├── assets/js/ghaith-v2.js      interactions (JS natif, aucune dépendance)
    ├── assets/video/               pluie-lagon.webm / .mp4 / poster
    ├── assets/brand/               logo Partage (+ version recadrée « serre »)
    └── WEB-INF/
        ├── jspf/header.jspf        3 mises en page : app (barre droite), public, auth
        ├── jspf/icones.jspf        sprite d'icônes SVG
        └── jsp/…                   les 20 pages, mêmes formulaires et mêmes paramètres que la v1
```
