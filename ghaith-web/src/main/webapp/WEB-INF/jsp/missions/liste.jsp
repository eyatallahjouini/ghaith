<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Missions" />
<c:set var="menu" value="missions" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Missions de transport</h1>

<c:if test="${empty vehicules}">
  <div class="alerte alerte-info">Pour accepter une mission, <a href="${ctx}/profil">ajoutez un véhicule</a> à votre profil.</div>
</c:if>

<c:if test="${not empty enCours}">
  <div class="carte">
    <h2>Mes missions en cours</h2>
    <div class="table-wrap"><table>
      <tr><th>Don</th><th>Statut</th><th>Récupération</th><th>Destination</th><th></th></tr>
      <c:forEach var="m" items="${enCours}">
        <tr>
          <td><c:out value="${m.don.titre}" /></td>
          <td><span class="badge badge-${m.don.statut.couleur}">${m.don.statut.libelle}</span></td>
          <td class="small"><c:out value="${m.don.adresseRecuperation}" />, <c:out value="${m.don.ville}" /></td>
          <td class="small"><c:out value="${empty m.don.beneficiaire ? m.don.association.nom : m.don.beneficiaire.nom}" /></td>
          <td><a class="btn btn-petit" href="${ctx}/missions/detail?id=${m.id}">Suivre</a></td>
        </tr>
      </c:forEach>
    </table></div>
  </div>
</c:if>

<div class="entete-page" style="margin-top:8px">
  <h2 style="margin:0">Dons qui attendent un bénévole</h2>
  <form class="filtres" method="get" action="${ctx}/missions">
    <div class="champ">
      <label for="ville" class="small">Ville</label>
      <input type="search" id="ville" name="ville" value="<c:out value='${ville}'/>" placeholder="Toutes">
    </div>
    <button class="btn btn-secondaire" type="submit">Filtrer</button>
  </form>
</div>

<c:choose>
  <c:when test="${empty disponibles}">
    <div class="carte vide">Aucun don à transporter pour le moment<c:if test="${not empty ville}"> à <c:out value="${ville}" /></c:if>.</div>
  </c:when>
  <c:otherwise>
    <div class="grille">
      <c:forEach var="d" items="${disponibles}">
        <a class="carte don-carte" href="${ctx}/dons/detail?id=${d.id}">
          <img src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy">
          <div class="corps">
            <span class="titre"><c:out value="${d.titre}" /></span>
            <span class="small"><strong><c:out value="${d.ville}" /></strong> → <c:out value="${d.association.nom}" /></span>
            <span class="small muted">${d.vehiculeMinimum.libelle} minimum · avant le ${g:date(d.dateLimite)}</span>
          </div>
        </a>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>

<c:if test="${not empty terminees}">
  <div class="carte" style="margin-top:24px">
    <h2>Historique de mes missions</h2>
    <div class="table-wrap"><table>
      <tr><th>Don</th><th>Mission</th><th>Statut du don</th><th>Acceptée le</th></tr>
      <c:forEach var="m" items="${terminees}">
        <tr>
          <td><a href="${ctx}/missions/detail?id=${m.id}"><c:out value="${m.don.titre}" /></a></td>
          <td>${m.statut.libelle}</td>
          <td><span class="badge badge-${m.don.statut.couleur}">${m.don.statut.libelle}</span></td>
          <td class="small">${g:date(m.dateAcceptation)}</td>
        </tr>
      </c:forEach>
    </table></div>
  </div>
</c:if>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
