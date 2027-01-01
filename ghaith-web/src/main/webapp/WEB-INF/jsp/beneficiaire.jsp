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
    <c:set var="jeton" value="${beneficiaire.token}" />
    <c:set var="urlPhoto" value="${ctx}/beneficiaire/photo?t=${fn:escapeXml(jeton)}&amp;id=" />
    <c:set var="urlQr" value="${ctx}/beneficiaire/qr?t=${fn:escapeXml(jeton)}&amp;id=" />
    <c:set var="urlProbleme" value="${ctx}/beneficiaire/litige" />
    <c:forEach var="d" items="${dons}">
      <%@ include file="/WEB-INF/jspf/don-recu.jspf" %>
    </c:forEach>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
