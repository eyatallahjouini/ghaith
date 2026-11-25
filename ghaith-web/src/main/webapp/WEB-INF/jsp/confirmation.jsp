<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Confirmer la réception" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="s" value="${don.statut.name()}" />

<div class="carte boite-auth" style="max-width:560px">
  <img class="logo" src="${ctx}/assets/brand/ghaith-symbol.svg" alt="" style="height:64px">
  <h1 style="text-align:center">Avez-vous bien reçu ce don ?</h1>

  <dl class="infos" style="margin:16px 0">
    <dt>Don</dt><dd><strong><c:out value="${don.titre}" /></strong> (<c:out value="${don.quantite}" />)</dd>
    <dt>Apporté par</dt><dd><c:out value="${mission.transporteur.prenom}" /></dd>
    <dt>Association</dt><dd><c:out value="${don.association.nom}" /></dd>
    <c:if test="${not empty don.beneficiaire}"><dt>Pour</dt><dd><c:out value="${don.beneficiaire.nom}" /></dd></c:if>
  </dl>

  <c:choose>
    <c:when test="${mission.qrUtilise}">
      <div class="alerte alerte-info">Ce QR code a déjà été utilisé. Statut du don : <strong>${don.statut.libelle}</strong>.</div>
    </c:when>
    <c:when test="${not mission.qrValide}">
      <div class="alerte alerte-erreur">Ce QR code a expiré. Demandez au bénévole d'en générer un nouveau.</div>
    </c:when>
    <c:when test="${s == 'RECUPERE'}">
      <div class="alerte alerte-info">Le bénévole doit d'abord enregistrer la livraison (photo) sur son téléphone, puis rechargez cette page.</div>
    </c:when>
    <c:when test="${s == 'LIVRE'}">
      <form method="post" action="${ctx}/confirmation">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="code" value="<c:out value='${code}'/>">
        <div class="champ">
          <label for="commentaire">Un mot pour le donateur ou un problème à signaler</label>
          <textarea id="commentaire" name="commentaire" maxlength="500" placeholder="Facultatif si tout va bien, obligatoire en cas de problème"></textarea>
        </div>
        <div class="actions">
          <button class="btn" type="submit" name="reponse" value="recu">✓ Oui, je l'ai bien reçu</button>
          <button class="btn btn-danger" type="submit" name="reponse" value="probleme">Signaler un problème</button>
        </div>
      </form>
    </c:when>
    <c:otherwise>
      <div class="alerte alerte-info">Statut du don : <strong>${don.statut.libelle}</strong>.</div>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
