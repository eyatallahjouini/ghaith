<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mes dons" />
<c:set var="menu" value="dons" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <h1>Mes dons</h1>
  <a class="btn" href="${ctx}/dons/nouveau">+ Déclarer un don</a>
</div>

<c:choose>
  <c:when test="${empty dons}">
    <div class="carte vide">
      <p>Vous n'avez encore déclaré aucun don.</p>
      <a class="btn" href="${ctx}/dons/nouveau">Déclarer mon premier don</a>
    </div>
  </c:when>
  <c:otherwise>
    <div class="grille">
      <c:forEach var="d" items="${dons}">
        <a class="carte don-carte" href="${ctx}/dons/detail?id=${d.id}">
          <img src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy">
          <div class="corps">
            <span><span class="badge badge-${d.statut.couleur}">${d.statut.libelle}</span></span>
            <span class="titre"><c:out value="${d.titre}" /></span>
            <span class="small muted">${d.categorie.libelle} · <c:out value="${d.gouvernorat.libelle}" /> · ${g:date(d.dateCreation)}</span>
          </div>
        </a>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
