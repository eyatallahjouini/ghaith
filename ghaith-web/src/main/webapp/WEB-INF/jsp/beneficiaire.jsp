<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mes dons à recevoir" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div>
    <p class="small muted" style="margin:0">Espace bénéficiaire · lien personnel, ne le partagez pas</p>
    <h1>Bonjour <c:out value="${beneficiaire.nom}" /></h1>
    <p class="muted" style="margin:0">Suivi par <c:out value="${beneficiaire.association.nom}" />
      <c:if test="${not empty beneficiaire.association.telephone}"> · <c:out value="${beneficiaire.association.telephone}" /></c:if></p>
  </div>
</div>

<c:choose>
  <c:when test="${empty dons}">
    <div class="carte vide">Aucun don ne vous est encore attribué. Votre association vous préviendra.</div>
  </c:when>
  <c:otherwise>
    <c:forEach var="d" items="${dons}">
      <div class="carte">
        <div class="entete-page" style="margin-bottom:8px">
          <h2 style="margin:0"><c:out value="${d.titre}" /></h2>
          <span class="badge badge-${d.statut.couleur}">${d.statut.libelle}</span>
        </div>
        <p class="small muted">${d.categorie.libelle} · <c:out value="${d.quantite}" />
          <c:if test="${not empty d.mission}"> · transporté par <c:out value="${d.mission.transporteur.prenom}" /></c:if></p>
        <div class="galerie" style="margin-bottom:12px">
          <c:forEach var="p" items="${d.photos}">
            <figure><img src="${ctx}/beneficiaire/photo?t=${fn:escapeXml(beneficiaire.token)}&amp;id=${p.id}" alt="${p.type.libelle}" loading="lazy">
              <figcaption>${p.type.libelle}</figcaption></figure>
          </c:forEach>
        </div>
        <c:choose>
          <c:when test="${d.statut.name() == 'VALIDE'}"><p>Un bénévole va bientôt prendre ce don en charge.</p></c:when>
          <c:when test="${d.statut.name() == 'AFFECTE'}"><p>Un bénévole va récupérer ce don chez le donateur.</p></c:when>
          <c:when test="${d.statut.name() == 'RECUPERE'}"><p>Le don est en route vers vous. À l'arrivée, scannez le QR code du bénévole.</p></c:when>
          <c:when test="${d.statut.name() == 'LIVRE'}">
            <p>Le bénévole indique avoir livré ce don. Scannez son QR code, ou saisissez le code à 6 chiffres qu'il vous montre.</p>
            <form method="post" action="${ctx}/beneficiaire/code" class="actions" style="margin-bottom:10px">
              <input type="hidden" name="csrf" value="${csrf}">
              <input type="hidden" name="t" value="<c:out value='${beneficiaire.token}'/>">
              <input type="hidden" name="donId" value="${d.id}">
              <label for="code${d.id}" class="sr-only">Code de livraison</label>
              <input type="text" id="code${d.id}" name="code" required inputmode="numeric" pattern="[0-9 ]{6,7}" maxlength="7"
                     placeholder="123456" autocomplete="one-time-code" style="max-width:10em">
              <button class="btn" type="submit">J'ai bien reçu le don</button>
            </form>
            <details>
              <summary>Je n'ai rien reçu / il y a un problème</summary>
              <form method="post" action="${ctx}/beneficiaire/litige" style="margin-top:10px">
                <input type="hidden" name="csrf" value="${csrf}">
                <input type="hidden" name="t" value="<c:out value='${beneficiaire.token}'/>">
                <input type="hidden" name="donId" value="${d.id}">
                <div class="champ"><label for="desc${d.id}">Décrivez le problème</label>
                  <textarea id="desc${d.id}" name="description" required maxlength="500"></textarea></div>
                <button class="btn btn-danger" type="submit">Signaler</button>
              </form>
            </details>
          </c:when>
          <c:when test="${d.statut.name() == 'CONFIRME'}"><p>✓ Reçu et confirmé. Merci !</p></c:when>
          <c:when test="${d.statut.name() == 'LITIGE'}"><p>Votre signalement est en cours de traitement.</p></c:when>
        </c:choose>
      </div>
    </c:forEach>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
