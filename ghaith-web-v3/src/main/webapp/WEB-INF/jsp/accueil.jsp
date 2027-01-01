<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="layout" value="public" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<%-- ===== HERO : texte + quatre objets donnés ===== --%>
<section class="hero">
  <div class="conteneur hero-grille">
    <div>
      <span class="surtitre" data-reveal style="--i:0"><span class="puce"><svg class="ic bat toujours" style="width:14px;height:14px"><use href="#i-goutte"/></svg></span>
        <span lang="ar" class="arabe">غيث</span>&nbsp;· la pluie qui fait du bien</span>
      <h1>Vos dons en nature, livrés
        <span class="souligne">près de chez vous<svg viewBox="0 0 200 20" preserveAspectRatio="none" aria-hidden="true"><path d="M4 14 C 50 4, 120 4, 196 12"/></svg></span></h1>
      <p class="chapeau" data-reveal style="--i:3">Ghaith relie les donateurs, des citoyens bénévoles qui ont un véhicule et les bénéficiaires
        suivis par nos associations partenaires. Chaque livraison est prouvée par des photos, un QR code à usage unique
        et la confirmation du bénéficiaire.</p>
      <div class="actions" data-reveal style="--i:4">
        <a class="btn btn-grand anime" href="${ctx}/inscription"><svg class="ic saut"><use href="#i-don"/></svg>Créer mon compte</a>
        <a class="btn btn-grand btn-secondaire anime" href="${ctx}/login">J'ai déjà un compte<svg class="ic glisse-auto"><use href="#i-fleche"/></svg></a>
      </div>
      <div class="hero-preuves" data-reveal style="--i:5">
        <span><svg class="ic"><use href="#i-photo"/></svg>Photos à chaque étape</span>
        <span><svg class="ic"><use href="#i-qr"/></svg>QR code à usage unique</span>
        <span><svg class="ic"><use href="#i-bouclier"/></svg>Associations vérifiées</span>
      </div>
    </div>

    <div class="mosaique" data-reveal="zoom" style="--i:2">
      <img src="${ctx}/assets/img/produits/machine-a-laver.webp" alt="Machine à laver blanche" width="720" height="540">
      <img src="${ctx}/assets/img/produits/canape-trois-places.webp" alt="Canapé gris clair" width="720" height="540">
      <img src="${ctx}/assets/img/produits/vetements-d-hiver-enfants.webp" alt="Manteaux d'enfants sur des cintres" width="720" height="540">
      <img src="${ctx}/assets/img/produits/carton-de-livres-pour-enfants.webp" alt="Livres pour enfants" width="720" height="540">
    </div>
  </div>
</section>

<%-- ===== CHIFFRES ===== --%>
<div class="conteneur" id="chiffres">
  <div class="bande-chiffres" data-reveal>
    <div class="chiffre-grand"><span class="ic-rond"><svg class="ic ic-lg"><use href="#i-ok"/></svg></span>
      <div><div class="valeur" data-count="${empty nbConfirmes ? 0 : nbConfirmes}">${empty nbConfirmes ? 0 : nbConfirmes}</div><div class="libelle">dons arrivés à destination</div></div></div>
    <div class="chiffre-grand"><span class="ic-rond"><svg class="ic ic-lg"><use href="#i-camion"/></svg></span>
      <div><div class="valeur" data-count="${empty nbDisponibles ? 0 : nbDisponibles}">${empty nbDisponibles ? 0 : nbDisponibles}</div><div class="libelle">dons attendent un bénévole</div></div></div>
    <div class="chiffre-grand"><span class="ic-rond"><svg class="ic ic-lg"><use href="#i-association"/></svg></span>
      <div><div class="valeur" data-count="${nbAssociations}">${nbAssociations}</div><div class="libelle">associations partenaires</div></div></div>
  </div>
</div>

<%-- ===== OBJETS : une photo par catégorie de don ===== --%>
<section class="section" id="objets">
  <div class="conteneur">
    <div class="section-titre" data-reveal>
      <h2>Ce que vous pouvez donner</h2>
      <p class="muted">Un objet en bon état, une photo, et un bénévole passe le chercher.</p>
    </div>
    <div class="objets">
      <article class="objet" data-reveal style="--i:0">
        <img src="${ctx}/assets/img/produits/refrigerateur-en-bon-etat.webp" alt="" width="720" height="540" loading="lazy">
        <h3>Électroménager</h3><p>Réfrigérateur, machine à laver, cuisinière</p>
      </article>
      <article class="objet" data-reveal style="--i:1">
        <img src="${ctx}/assets/img/produits/table-et-quatre-chaises.webp" alt="" width="720" height="540" loading="lazy">
        <h3>Meubles</h3><p>Table, armoire, canapé</p>
      </article>
      <article class="objet" data-reveal style="--i:2">
        <img src="${ctx}/assets/img/produits/vetements-femme.webp" alt="" width="720" height="540" loading="lazy">
        <h3>Vêtements</h3><p>Adultes et enfants, propres et triés</p>
      </article>
      <article class="objet" data-reveal style="--i:3">
        <img src="${ctx}/assets/img/produits/couffin-alimentaire-du-mois.webp" alt="" width="720" height="540" loading="lazy">
        <h3>Alimentaire</h3><p>Conserves, pâtes, semoule, huile</p>
      </article>
      <article class="objet" data-reveal style="--i:0">
        <img src="${ctx}/assets/img/produits/cartables-et-cahiers.webp" alt="" width="720" height="540" loading="lazy">
        <h3>Fournitures scolaires</h3><p>Cartables, cahiers, manuels</p>
      </article>
      <article class="objet" data-reveal style="--i:1">
        <img src="${ctx}/assets/img/produits/fauteuil-roulant.webp" alt="" width="720" height="540" loading="lazy">
        <h3>Matériel médical</h3><p>Fauteuil roulant, déambulateur</p>
      </article>
      <article class="objet" data-reveal style="--i:2">
        <img src="${ctx}/assets/img/produits/lot-de-jouets.webp" alt="" width="720" height="540" loading="lazy">
        <h3>Jouets</h3><p>Peluches, puzzles, jeux complets</p>
      </article>
      <article class="objet" data-reveal style="--i:3">
        <img src="${ctx}/assets/img/produits/couvertures-et-draps.webp" alt="" width="720" height="540" loading="lazy">
        <h3>Autre</h3><p>Couvertures, draps, poussette</p>
      </article>
    </div>
  </div>
</section>

<%-- ===== PARCOURS ===== --%>
<section class="section" id="parcours" style="padding-top:0">
  <div class="conteneur">
    <div class="section-titre" data-reveal>
      <span class="etiquette">Comment ça marche</span>
      <h2>Comment se passe un don</h2>
      <p class="muted">Chaque étape est enregistrée, du dépôt jusqu'à la réception.</p>
    </div>
    <div class="parcours">
      <article class="etape-carte anime" data-reveal style="--i:0">
        <span class="num">01</span><div class="bulle"><svg class="ic ic-lg saut"><use href="#i-photo"/></svg></div>
        <h3>Le donateur déclare</h3><p>Photo, adresse de récupération et numéro de téléphone.</p>
      </article>
      <article class="etape-carte anime" data-reveal style="--i:1">
        <span class="num">02</span><div class="bulle"><svg class="ic ic-lg trace"><use href="#i-bouclier"/></svg></div>
        <h3>L'administrateur attribue</h3><p>Les familles demandent le don. Il vérifie avec l'association et accepte une demande.</p>
      </article>
      <article class="etape-carte anime" data-reveal style="--i:2">
        <span class="num">03</span><div class="bulle"><svg class="ic ic-lg roule"><use href="#i-camion"/></svg></div>
        <h3>Un bénévole transporte</h3><p>Il accepte la mission avec un véhicule adapté et photographie la récupération.</p>
      </article>
      <article class="etape-carte anime" data-reveal style="--i:3">
        <span class="num">04</span><div class="bulle"><svg class="ic ic-lg trace"><use href="#i-qr"/></svg></div>
        <h3>Le bénéficiaire confirme</h3><p>Il donne son code à usage unique au bénévole : la livraison est prouvée.</p>
      </article>
    </div>
  </div>
</section>

<%-- ===== PREUVES ===== --%>
<section class="section" style="padding-top:0">
  <div class="conteneur">
    <div class="section-titre" data-reveal>
      <span class="etiquette">Confiance</span>
      <h2>Comment on vérifie chaque livraison</h2>
    </div>
    <div class="preuves-grille">
      <div class="preuve anime" data-reveal style="--i:0">
        <svg class="ic ic-xl saut"><use href="#i-photo"/></svg>
        <h3>Des photos datées</h3><p class="muted">Au dépôt, à la récupération et à la livraison. Chacun voit le même don à chaque étape.</p></div>
      <div class="preuve anime" data-reveal style="--i:1">
        <svg class="ic ic-xl trace"><use href="#i-qr"/></svg>
        <h3>Un QR code unique</h3><p class="muted">Seul le bénéficiaire le voit. Il est valable une seule fois et pour une durée limitée.</p></div>
      <div class="preuve anime" data-reveal style="--i:2">
        <svg class="ic ic-xl bat"><use href="#i-beneficiaire"/></svg>
        <h3>La parole du bénéficiaire</h3><p class="muted">Il donne son code quand il a le don, ou signale un problème. Sans compte, il utilise un lien secret.</p></div>
    </div>
  </div>
</section>

<%-- ===== APPEL À L'ACTION ===== --%>
<section class="section" style="padding-top:0">
  <div class="conteneur">
    <div class="appel" data-reveal="zoom">
      <span class="etiquette">Rejoindre Ghaith</span>
      <h2>Vous avez quelque chose à donner&nbsp;?</h2>
      <p class="muted" style="max-width:52ch;margin-inline:auto">Un seul compte pour donner, demander un don et, si vous avez un véhicule, transporter.</p>
      <div class="actions" style="justify-content:center;margin-top:24px">
        <a class="btn btn-grand anime" href="${ctx}/inscription"><svg class="ic saut"><use href="#i-plus"/></svg>Créer mon compte</a>
        <a class="btn btn-grand btn-secondaire" href="${ctx}/login">Connexion</a>
      </div>
    </div>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
