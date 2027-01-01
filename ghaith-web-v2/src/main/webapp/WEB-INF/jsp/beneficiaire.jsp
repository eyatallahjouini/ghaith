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
    <c:set var="jeton" value="${beneficiaire.token}" />
    <c:set var="urlPhoto" value="${ctx}/beneficiaire/photo?t=${fn:escapeXml(jeton)}&amp;id=" />
    <c:set var="urlQr" value="${ctx}/beneficiaire/qr?t=${fn:escapeXml(jeton)}&amp;id=" />
    <c:set var="urlProbleme" value="${ctx}/beneficiaire/litige" />
    <c:forEach var="d" items="${dons}">
      <%@ include file="/WEB-INF/jspf/don-recu.jspf" %>
    </c:forEach>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
