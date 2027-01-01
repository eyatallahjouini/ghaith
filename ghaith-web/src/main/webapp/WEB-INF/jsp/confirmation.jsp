<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Confirmer la livraison" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="s" value="${don.statut.name()}" />

<div class="carte boite-auth" style="max-width:560px">
  <img class="logo" src="${ctx}/assets/brand/ghaith-symbol.svg" alt="" style="height:64px">
  <h1 style="text-align:center">Confirmer la livraison</h1>

  <dl class="infos" style="margin:16px 0">
    <dt>Don</dt><dd><strong><c:out value="${don.titre}" /></strong> (<c:out value="${don.quantite}" />)</dd>
    <dt>Association</dt><dd><c:out value="${don.association.nom}" /></dd>
    <c:if test="${not empty don.beneficiaire}"><dt>Pour</dt><dd><c:out value="${don.beneficiaire.nom}" /></dd></c:if>
  </dl>

  <c:choose>
    <c:when test="${mission.qrUtilise}">
      <div class="alerte alerte-info"><span>Ce QR code a déjà été utilisé. Statut du don&nbsp;: <strong>${don.statut.libelle}</strong>.</span></div>
    </c:when>
    <c:when test="${mission.codeBloque}">
      <div class="alerte alerte-erreur"><span>Code bloqué après trop de codes faux. Contactez l'administrateur.</span></div>
    </c:when>
    <c:when test="${not mission.qrValide}">
      <div class="alerte alerte-erreur"><span>Ce QR code a expiré. <a href="${ctx}/missions/detail?id=${mission.id}">Envoyez un nouveau code</a> au bénéficiaire.</span></div>
    </c:when>
    <c:when test="${s == 'RECUPERE'}">
      <div class="alerte alerte-info"><span>Enregistrez d'abord la livraison avec une photo sur <a href="${ctx}/missions/detail?id=${mission.id}">la page de la mission</a>.</span></div>
    </c:when>
    <c:when test="${s == 'LIVRE'}">
      <form method="post" action="${ctx}/confirmation">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="code" value="<c:out value='${code}'/>">
        <button class="btn btn-bloc" type="submit">Confirmer la livraison</button>
      </form>
    </c:when>
    <c:otherwise>
      <div class="alerte alerte-info"><span>Statut du don&nbsp;: <strong>${don.statut.libelle}</strong>.</span></div>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
