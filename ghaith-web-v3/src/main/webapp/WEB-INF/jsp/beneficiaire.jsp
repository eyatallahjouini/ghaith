<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mes dons à recevoir" />
<c:set var="layout" value="public" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="conteneur" style="padding-top:110px;padding-bottom:64px;max-width:900px">
  <section class="bienvenue" data-reveal>
    <svg class="anneaux" viewBox="0 0 220 220" aria-hidden="true"><circle cx="110" cy="110" r="60"/><circle cx="110" cy="110" r="60"/><circle cx="110" cy="110" r="60"/></svg>
    <div>
      <span class="surtitre"><span class="puce"><svg class="ic" style="width:14px;height:14px"><use href="#i-cle"/></svg></span>Lien personnel, ne le partagez pas</span>
      <h1 style="margin-top:16px">Bonjour <c:out value="${beneficiaire.nom}" /></h1>
      <p>Suivi par <strong><c:out value="${beneficiaire.association.nom}" /></strong>
        <c:if test="${not empty beneficiaire.association.telephone}"> · <a href="tel:${fn:escapeXml(beneficiaire.association.telephone)}"><c:out value="${beneficiaire.association.telephone}" /></a></c:if></p>
    </div>
  </section>

  <c:choose>
    <c:when test="${empty dons}">
      <div class="carte etat-vide"><svg class="ic ic-xl"><use href="#i-colis"/></svg><p>Aucun don ne vous est encore attribué. Votre association vous préviendra.</p></div>
    </c:when>
    <c:otherwise>
      <c:forEach var="d" items="${dons}" varStatus="i">
        <section class="carte" data-reveal style="--i:${i.index % 4}">
          <div class="carte-tete">
            <h2><c:out value="${d.titre}" /></h2>
            <span class="badge s-${d.statut}">${d.statut.libelle}</span>
          </div>
          <p class="small muted">${d.categorie.libelle} · <c:out value="${d.quantite}" />
            <c:if test="${not empty d.mission}"> · transporté par <c:out value="${d.mission.transporteur.prenom}" /></c:if></p>
          <div class="galerie" style="margin-bottom:16px">
            <c:forEach var="p" items="${d.photos}">
              <figure><img src="${ctx}/beneficiaire/photo?t=${fn:escapeXml(beneficiaire.token)}&amp;id=${p.id}" alt="${p.type.libelle}" loading="lazy">
                <figcaption>${p.type.libelle}</figcaption></figure>
            </c:forEach>
          </div>
          <c:choose>
            <c:when test="${d.statut.name() == 'VALIDE'}"><div class="alerte alerte-info"><svg class="ic"><use href="#i-horloge"/></svg><span>Un bénévole va bientôt prendre ce don en charge.</span></div></c:when>
            <c:when test="${d.statut.name() == 'AFFECTE'}"><div class="alerte alerte-info"><svg class="ic"><use href="#i-camion"/></svg><span>Un bénévole va récupérer ce don chez le donateur.</span></div></c:when>
            <c:when test="${d.statut.name() == 'RECUPERE'}"><div class="alerte alerte-info"><svg class="ic"><use href="#i-camion"/></svg><span>Le don est en route vers vous. À l'arrivée, scannez le QR code du bénévole.</span></div></c:when>
            <c:when test="${d.statut.name() == 'LIVRE'}">
              <div class="alerte alerte-info"><svg class="ic"><use href="#i-qr"/></svg><span>Le bénévole indique avoir livré ce don. Scannez son QR code, ou saisissez le code à 6 chiffres qu'il vous montre.</span></div>
              <form method="post" action="${ctx}/beneficiaire/code" class="actions" style="margin-bottom:12px">
                <input type="hidden" name="csrf" value="${csrf}">
                <input type="hidden" name="t" value="<c:out value='${beneficiaire.token}'/>">
                <input type="hidden" name="donId" value="${d.id}">
                <label for="code${d.id}" class="sr-only">Code de livraison</label>
                <input type="text" id="code${d.id}" name="code" required inputmode="numeric" pattern="[0-9 ]{6,7}" maxlength="7"
                       placeholder="123456" autocomplete="one-time-code" style="max-width:10em">
                <button class="btn anime" type="submit"><svg class="ic saut"><use href="#i-ok"/></svg>J'ai bien reçu le don</button>
              </form>
              <details>
                <summary>Je n'ai rien reçu / il y a un problème</summary>
                <form method="post" action="${ctx}/beneficiaire/litige">
                  <input type="hidden" name="csrf" value="${csrf}">
                  <input type="hidden" name="t" value="<c:out value='${beneficiaire.token}'/>">
                  <input type="hidden" name="donId" value="${d.id}">
                  <div class="champ"><label for="desc${d.id}">Décrivez le problème</label>
                    <textarea id="desc${d.id}" name="description" required maxlength="500"></textarea></div>
                  <button class="btn btn-danger" type="submit">Signaler</button>
                </form>
              </details>
            </c:when>
            <c:when test="${d.statut.name() == 'CONFIRME'}"><div class="alerte alerte-succes"><svg class="ic"><use href="#i-ok"/></svg><span>Reçu et confirmé. Merci&nbsp;!</span></div></c:when>
            <c:when test="${d.statut.name() == 'LITIGE'}"><div class="alerte alerte-erreur"><svg class="ic"><use href="#i-alerte"/></svg><span>Votre signalement est en cours de traitement.</span></div></c:when>
          </c:choose>
        </section>
      </c:forEach>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
