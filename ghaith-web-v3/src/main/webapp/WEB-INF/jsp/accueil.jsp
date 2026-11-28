<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="layout" value="public" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<%-- ===== HERO : vidéo « pluie sur le lagon » en fond + scène animée ===== --%>
<section class="hero">
  <video class="hero-video" data-fond autoplay muted loop playsinline preload="auto" poster="${ctx}/assets/video/pluie-lagon-poster.jpg" aria-hidden="true">
    <source src="${ctx}/assets/video/pluie-lagon.webm" type="video/webm">
    <source src="${ctx}/assets/video/pluie-lagon.mp4" type="video/mp4">
  </video>
  <div class="hero-video-voile" aria-hidden="true"></div>

  <div class="conteneur hero-grille">
    <div>
      <span class="surtitre" data-reveal style="--i:0"><span class="puce"><svg class="ic bat toujours" style="width:14px;height:14px"><use href="#i-goutte"/></svg></span>
        <span lang="ar" class="arabe">غيث</span>&nbsp;· la pluie qui fait du bien</span>
      <h1 data-mots>Donner, transporter, recevoir&nbsp;: une solidarité
        <span class="souligne">prouvée<svg viewBox="0 0 200 20" preserveAspectRatio="none" aria-hidden="true"><path d="M4 14 C 50 4, 120 4, 196 12"/></svg></span>
        de bout en bout.</h1>
      <p class="chapeau" data-reveal style="--i:3">Ghaith relie les donateurs, des citoyens bénévoles qui ont un véhicule et les bénéficiaires
        suivis par nos associations partenaires. Chaque livraison est prouvée par des photos, un QR code à usage unique
        et la confirmation du bénéficiaire.</p>
      <div class="actions" data-reveal style="--i:4">
        <a class="btn btn-grand anime" href="${ctx}/inscription"><svg class="ic saut"><use href="#i-don"/></svg>Je veux donner ou transporter</a>
        <a class="btn btn-grand btn-secondaire anime" href="${ctx}/login">J'ai déjà un compte<svg class="ic glisse-auto"><use href="#i-fleche"/></svg></a>
      </div>
      <div class="hero-preuves" data-reveal style="--i:5">
        <span><svg class="ic"><use href="#i-photo"/></svg>Photos à chaque étape</span>
        <span><svg class="ic"><use href="#i-qr"/></svg>QR code à usage unique</span>
        <span><svg class="ic"><use href="#i-bouclier"/></svg>Associations vérifiées</span>
      </div>
    </div>

    <div class="scene" data-reveal="zoom" style="--i:2" aria-hidden="true">
      <svg class="route" viewBox="0 0 520 520">
        <path class="chemin-fond" d="M120 90 C 360 60, 480 200, 380 270 S 120 330, 170 440"/>
        <path class="chemin" d="M120 90 C 360 60, 480 200, 380 270 S 120 330, 170 440"/>
        <circle class="onde-cercle" cx="260" cy="258" r="120"/>
        <circle class="onde-cercle o2" cx="260" cy="258" r="120"/>
        <circle class="onde-cercle o3" cx="260" cy="258" r="120"/>
        <g transform="translate(206 178) scale(.46)"><g class="symbole">
          <image href="${ctx}/assets/brand/ghaith-symbol.svg" width="234" height="314"/>
        </g></g>
        <%-- petit camion qui suit la route --%>
        <g>
          <circle r="20" fill="#fff" stroke="#9ED2D6" stroke-width="2"/>
          <g transform="translate(-11 -11) scale(.92)" fill="none" stroke="#1E5A60" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
            <path d="M2.5 6.5h11v10h-11z"/><path d="M13.5 9.5h4l3.5 3.5v3.5h-7.5"/><circle cx="6.5" cy="17.5" r="2"/><circle cx="17" cy="17.5" r="2"/>
          </g>
          <animateMotion dur="9s" repeatCount="indefinite" rotate="0" keyPoints="0;1" keyTimes="0;1" calcMode="linear"
                         path="M120 90 C 360 60, 480 200, 380 270 S 120 330, 170 440"/>
        </g>
      </svg>
      <div class="scene-carte c1"><span class="pastille-ic"><svg class="ic"><use href="#i-don"/></svg></span>
        <span><strong>Réfrigérateur</strong><span class="badge s-VALIDE">Validé</span></span></div>
      <div class="scene-carte c2"><span class="pastille-ic"><svg class="ic"><use href="#i-camion"/></svg></span>
        <span><strong>Youssef est en route</strong><span class="muted small">Tunis → Ariana</span></span></div>
      <div class="scene-carte c3"><span class="pastille-ic"><svg class="ic"><use href="#i-ok"/></svg></span>
        <span><strong>Reçu par la famille</strong><span class="badge s-CONFIRME">Confirmé</span></span></div>
    </div>
  </div>
  <a class="defiler-indice" href="#chiffres" aria-label="Découvrir la suite"><span></span>Découvrir</a>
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

<%-- ===== PARCOURS : la ligne se dessine pendant le défilement ===== --%>
<section class="section" id="parcours">
  <div class="conteneur">
    <div class="section-titre" data-reveal>
      <span class="etiquette">Comment ça marche</span>
      <h2>Quatre étapes, zéro don perdu en route</h2>
      <p class="muted">Du salon du donateur jusqu'à la porte du bénéficiaire, chaque passage de main est enregistré.</p>
    </div>
    <div class="parcours">
      <svg class="parcours-ligne" viewBox="0 0 1000 4" preserveAspectRatio="none" aria-hidden="true">
        <path d="M0 2 H1000"/><path class="progres" d="M0 2 H1000"/>
      </svg>
      <article class="etape-carte anime" data-reveal style="--i:0">
        <span class="num">01</span><div class="bulle"><svg class="ic ic-lg saut"><use href="#i-photo"/></svg></div>
        <h3>Le donateur déclare</h3><p>Photo, adresse de récupération et numéro de téléphone, en deux minutes.</p>
      </article>
      <article class="etape-carte anime" data-reveal style="--i:1">
        <span class="num">02</span><div class="bulle"><svg class="ic ic-lg trace"><use href="#i-bouclier"/></svg></div>
        <h3>L'association valide</h3><p>L'administrateur vérifie le don et choisit l'association et le bénéficiaire.</p>
      </article>
      <article class="etape-carte anime" data-reveal style="--i:2">
        <span class="num">03</span><div class="bulle"><svg class="ic ic-lg roule"><use href="#i-camion"/></svg></div>
        <h3>Un bénévole transporte</h3><p>Il accepte la mission avec un véhicule adapté et photographie la récupération.</p>
      </article>
      <article class="etape-carte anime" data-reveal style="--i:3">
        <span class="num">04</span><div class="bulle"><svg class="ic ic-lg trace"><use href="#i-qr"/></svg></div>
        <h3>Le bénéficiaire confirme</h3><p>Il scanne le QR code à usage unique du bénévole : la livraison est prouvée.</p>
      </article>
    </div>
  </div>
</section>

<%-- ===== PREUVES ===== --%>
<section class="section" style="padding-top:0">
  <div class="conteneur">
    <div class="section-titre" data-reveal>
      <span class="etiquette">Confiance</span>
      <h2>Trois preuves pour chaque livraison</h2>
    </div>
    <div class="preuves-grille">
      <div class="preuve anime" data-reveal style="--i:0"><svg class="ic ic-xl saut"><use href="#i-photo"/></svg>
        <h3>Des photos datées</h3><p class="muted">Au dépôt, à la récupération et à la livraison. Chacun voit le même don à chaque étape.</p></div>
      <div class="preuve anime" data-reveal style="--i:1"><svg class="ic ic-xl trace"><use href="#i-qr"/></svg>
        <h3>Un QR code unique</h3><p class="muted">Généré pour chaque mission, valable une seule fois et pour une durée limitée.</p></div>
      <div class="preuve anime" data-reveal style="--i:2"><svg class="ic ic-xl bat"><use href="#i-beneficiaire"/></svg>
        <h3>La parole du bénéficiaire</h3><p class="muted">Il confirme la réception ou signale un problème, sans créer de compte, avec son lien secret.</p></div>
    </div>
  </div>
</section>

<%-- ===== APPEL À L'ACTION ===== --%>
<section class="section" style="padding-top:0">
  <div class="conteneur">
    <div class="appel" data-reveal="zoom">
      <div class="gouttes" aria-hidden="true"></div>
      <span class="etiquette">Rejoindre Ghaith</span>
      <h2>Un objet qui dort chez vous peut changer une journée ailleurs.</h2>
      <p class="muted" style="max-width:52ch;margin-inline:auto">Un seul compte pour donner et, si vous avez un véhicule, transporter des dons près de chez vous.</p>
      <div class="actions" style="justify-content:center;margin-top:24px">
        <a class="btn btn-grand anime" href="${ctx}/inscription"><svg class="ic saut"><use href="#i-plus"/></svg>Créer mon compte</a>
        <a class="btn btn-grand btn-secondaire" href="${ctx}/login">Connexion</a>
      </div>
    </div>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
