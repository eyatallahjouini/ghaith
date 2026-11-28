<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%@ page isErrorPage="true" %>
<c:set var="pageTitle" value="Oups" />
<c:set var="layout" value="centre" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="code" value="${empty requestScope['jakarta.servlet.error.status_code'] ? pageContext.response.status : requestScope['jakarta.servlet.error.status_code']}" />
<div class="boite-centre">
  <div class="grand-code" aria-hidden="true">${code}</div>
  <h1>
    <c:choose>
      <c:when test="${code == 404}">Page introuvable</c:when>
      <c:when test="${code == 403}">Accès refusé</c:when>
      <c:when test="${code == 410}">Lien expiré</c:when>
      <c:when test="${code >= 500}">Une erreur est survenue</c:when>
      <c:otherwise>Action impossible</c:otherwise>
    </c:choose>
  </h1>
  <p class="muted">
    <c:choose>
      <c:when test="${not empty messageErreur}"><c:out value="${messageErreur}" /></c:when>
      <c:when test="${code == 404}">Cette page n'existe pas ou a été supprimée.</c:when>
      <c:when test="${code == 403}">Vous n'avez pas les droits pour voir cette page.</c:when>
      <c:otherwise>Réessayez dans un instant. Si le problème continue, contactez l'équipe Ghaith.</c:otherwise>
    </c:choose>
  </p>
  <a class="btn btn-grand anime" href="${ctx}/"><svg class="ic glisse"><use href="#i-retour"/></svg>Retour à l'accueil</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
