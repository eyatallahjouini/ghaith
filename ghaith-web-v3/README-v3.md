# Ghaith v3 · interface « verre dépoli » (glassmorphism)

La **v1** (`ghaith-web/`) et la **v2** (`ghaith-web-v2/`) ne sont pas modifiées. Comme la v2, ce dossier ne contient
que la **couche vue** : le code Java (entités, DAO, services, servlets, ressource JAX-RS, filtres) est repris tel quel
depuis `../ghaith-web/src/main/java` (plugin `build-helper-maven-plugin`). Toute évolution du backend
(API JAX-RS, BCrypt, verrou de mission, gouvernorat, poids/capacité en kg, code court, suspension au litige)
est donc reprise automatiquement.

| | v1 | v2 | v3 |
|---|---|---|---|
| Dossier | `ghaith-web/` | `ghaith-web-v2/` | `ghaith-web-v3/` |
| WAR | `ghaith.war` | `ghaith-v2.war` | `ghaith-v3.war` |
| URL | /ghaith | /ghaith-v2 | http://localhost:8080/ghaith-v3 |
| Base | PostgreSQL 5433 | la même | la même |

Lancer : `.\scripts\demarrer-web-v3.ps1` (compile avec `mvn clean package`, déploie, démarre Tomcat).
Captures bureau et mobile de toutes les pages : `docs/captures-v3/`.

## Le principe du verre

1. **Un fond aux couleurs de Ghaith** : derrière tout, une « aurore » fixe aux couleurs de la marque (lagon `#9ED2D6`,
   pêche `#F5BFA1`, bleu des statuts). C'est ce fond
   que l'on devine à travers les cartes.
2. **Des surfaces translucides** (dégradés de blanc, sans `backdrop-filter`, trop lourd pour les petits PC), à 3 niveaux :
   | Niveau | Jeton | Utilisé pour |
   |---|---|---|
   | léger | `--verre-leger` | pied de page, encadrés secondaires |
   | normal | `--verre` | cartes, tuiles, cartes de don, étapes, boîtes centrées |
   | fort | `--verre-fort` | barre latérale, barre du haut au défilement, toasts, formulaire de connexion |
3. **L'épaisseur du verre** : liseré blanc (`--verre-bord`) + reflet intérieur (`--verre-reflet`) + ombre douce
   teintée lagon (`--sh-verre`). Les boutons sont des « gemmes » : couleur de la marque + reflet en haut.
4. **La lumière** : sur les cartes cliquables, un reflet suit la souris (`initLumiere()` dans `ghaith-v3.js`).
5. **La mise en page flotte** : barre latérale et barre du haut détachées des bords (12 px), coins arrondis.
   Sur la connexion et l'inscription, quatre photos d'objets donnés accompagnent le formulaire,
   qui est une plaque de verre.

Tout le reste est repris de la v2 : mêmes classes, mêmes JSP, mêmes animations (barre latérale à droite,
icônes animées, toasts, confettis, QR code…). La v3 est une **nouvelle couche** dans `ghaith-v3.css`
(section 11 « Couche VERRE » et section 12 « Repli accessible »), plus quelques jetons modifiés en section 1.

## Photographies

Le site utilise de vraies photos (Unsplash, licence gratuite), enregistrées dans `assets/img/produits/`.
Elles sont toutes en 720 x 540 et s'affichent au format 4/3. Auteurs et liens : `docs/CREDITS-PHOTOS.md`.

## Accessibilité (le point faible habituel du glassmorphism)

- **Contraste calculé au pire cas** (partie la plus transparente d'une carte, posée sur une tache + un disque lagon) :
  texte `#2B3A42` 9,1:1 ; gris secondaire assombri `#5A6C73 → #45565D` 5,9:1 ; gris discret
  `#8A9CA2 → #52656C` 4,7:1 ; liens `#256A71` 4,8:1 ; bord des champs `#627C82` 3,4:1 (WCAG 1.4.11).
  Seuils WCAG AA : 4,5:1 pour le texte, 3:1 pour les bords de champs.
- Texte foncé sur tous les boutons (jamais de blanc sur le lagon clair). Les 9 badges de statut restent **opaques**.
- **Repli opaque** automatique si : le navigateur ne gère pas `backdrop-filter`, l'utilisateur a demandé
  « réduire la transparence » (`prefers-reduced-transparency`), « plus de contraste » (`prefers-contrast: more`)
  ou le mode contraste élevé de Windows (`forced-colors`).
- `prefers-reduced-motion` : toutes les animations de la v2 sont coupées.
- Les tableaux défilent dans leur carte au lieu d'élargir la page.
- Vérification **axe-core (WCAG 2.1 A/AA) : 0 violation** sur 21 pages (public, utilisateur, transporteur, admin, bénéficiaire).

## Fichiers

```
ghaith-web-v3/
├── pom.xml                         reprend le Java de ../ghaith-web
└── src/main/webapp/
    ├── assets/css/ghaith-v3.css    design system v2 + couche verre (sections 11 et 12)
    ├── assets/js/ghaith-v3.js      interactions v2 + reflet lumineux
    └── WEB-INF/jsp/…               les pages (identiques à la v2, sauf 9 tuiles de statut de l'admin)
```
