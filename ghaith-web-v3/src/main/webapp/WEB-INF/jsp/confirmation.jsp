<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Confirmer la livraison" />
<c:set var="layout" value="centre" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="s" value="${don.statut.name()}" />

<div class="boite-centre">
  <img class="symbole" src="${ctx}/assets/brand/ghaith-symbol.svg" alt="" width="57" height="76">
  <h1>Confirmer la livraison</h1>

  <dl class="infos">
    <dt><svg class="ic"><use href="#i-don"/></svg>Don</dt><dd><strong><c:out value="${don.titre}" /></strong> (<c:out value="${don.quantite}" />)</dd>
    <dt><svg class="ic"><use href="#i-association"/></svg>Association</dt><dd><c:out value="${don.association.nom}" /></dd>
    <c:if test="${not empty don.beneficiaire}"><dt><svg class="ic"><use href="#i-beneficiaire"/></svg>Pour</dt><dd><c:out value="${don.beneficiaire.nom}" /></dd></c:if>
  </dl>

  <c:choose>
    <c:when test="${mission.qrUtilise}">
      <div class="alerte alerte-info" style="text-align:left"><svg class="ic"><use href="#i-info"/></svg><span>Ce QR code a déjà été utilisé. Statut du don&nbsp;: <strong>${don.statut.libelle}</strong>.</span></div>
    </c:when>
    <c:when test="${mission.codeBloque}">
      <div class="alerte alerte-erreur" style="text-align:left"><svg class="ic"><use href="#i-alerte"/></svg><span>Code bloqué après trop de codes faux. Contactez l'administrateur.</span></div>
    </c:when>
    <c:when test="${not mission.qrValide}">
      <div class="alerte alerte-erreur" style="text-align:left"><svg class="ic"><use href="#i-horloge"/></svg><span>Ce QR code a expiré. <a href="${ctx}/missions/detail?id=${mission.id}">Envoyez un nouveau code</a> au bénéficiaire.</span></div>
    </c:when>
    <c:when test="${s == 'RECUPERE'}">
      <div class="alerte alerte-info" style="text-align:left"><svg class="ic"><use href="#i-photo"/></svg><span>Enregistrez d'abord la livraison avec une photo sur <a href="${ctx}/missions/detail?id=${mission.id}">la page de la mission</a>.</span></div>
    </c:when>
    <c:when test="${s == 'LIVRE'}">
      <form method="post" action="${ctx}/confirmation">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="code" value="<c:out value='${code}'/>">
        <button class="btn btn-bloc" type="submit">Confirmer la livraison</button>
      </form>
    </c:when>
    <c:otherwise>
      <div class="alerte alerte-info" style="text-align:left"><svg class="ic"><use href="#i-info"/></svg><span>Statut du don&nbsp;: <strong>${don.statut.libelle}</strong>.</span></div>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
