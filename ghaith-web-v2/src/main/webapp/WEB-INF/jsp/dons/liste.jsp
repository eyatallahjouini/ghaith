<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mes dons" />
<c:set var="menu" value="dons" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div><h1>Mes dons</h1><p class="sous">${fn:length(dons)} don(s) déclaré(s). Suivez chacun jusqu'à sa confirmation.</p></div>
  <a class="btn anime" href="${ctx}/dons/nouveau"><svg class="ic tourne"><use href="#i-plus"/></svg>Déclarer un don</a>
</div>

<c:choose>
  <c:when test="${empty dons}">
    <div class="carte etat-vide">
      <svg class="ic ic-xl"><use href="#i-don"/></svg>
      <h2>Vous n'avez encore déclaré aucun don</h2>
      <p>Un meuble, des vêtements, un appareil&nbsp;: une photo suffit pour commencer.</p>
      <a class="btn" href="${ctx}/dons/nouveau">Déclarer mon premier don</a>
    </div>
  </c:when>
  <c:otherwise>
    <div class="grille">
      <c:forEach var="d" items="${dons}" varStatus="i">
        <a class="don-carte" href="${ctx}/dons/detail?id=${d.id}" data-reveal style="--i:${i.index % 6}">
          <div class="media"><img src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy">
            <span class="badge s-${d.statut}">${d.statut.libelle}</span></div>
          <div class="corps">
            <span class="titre"><c:out value="${d.titre}" /></span>
            <span class="meta">
              <span><svg class="ic"><use href="#i-colis"/></svg>${d.categorie.libelle}</span>
              <span><svg class="ic"><use href="#i-lieu"/></svg><c:out value="${d.gouvernorat.libelle}" /></span>
              <span><svg class="ic"><use href="#i-calendrier"/></svg>${g:date(d.dateCreation)}</span>
            </span>
          </div>
          <span class="aller" aria-hidden="true"><svg class="ic"><use href="#i-fleche"/></svg></span>
        </a>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
