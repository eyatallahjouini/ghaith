<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Missions" />
<c:set var="menu" value="missions" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Missions de transport</h1>

<c:if test="${moi.suspendu}">
  <div class="alerte alerte-erreur"><strong>Compte transporteur suspendu.</strong> Un bénéficiaire a signalé un problème sur une de vos
    livraisons : vous ne pouvez pas accepter de nouvelle mission tant que l'administrateur n'a pas clos le litige.</div>
</c:if>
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
          <td class="small"><c:out value="${m.don.adresseRecuperation}" />, <c:out value="${m.don.gouvernorat.libelle}" /></td>
          <td class="small"><c:out value="${empty m.don.beneficiaire ? m.don.association.nom : m.don.beneficiaire.nom}" /><c:if test="${not empty m.don.beneficiaire}">, <c:out value="${m.don.beneficiaire.ville}" /></c:if></td>
          <td><a class="btn btn-petit" href="${ctx}/missions/detail?id=${m.id}">Suivre</a></td>
        </tr>
      </c:forEach>
    </table></div>
  </div>
</c:if>

<div class="entete-page" style="margin-top:8px">
  <h2 style="margin:0">Dons qui attendent un bénévole · ${moi.gouvernorat.libelle}</h2>
  <p class="small muted" style="margin:0">Vous ne voyez que les dons de votre gouvernorat (modifiable dans <a href="${ctx}/profil">votre profil</a>).</p>
</div>

<c:choose>
  <c:when test="${empty disponibles}">
    <div class="carte vide">Aucun don à transporter pour le moment dans le gouvernorat de ${moi.gouvernorat.libelle}.</div>
  </c:when>
  <c:otherwise>
    <div class="grille">
      <c:forEach var="d" items="${disponibles}">
        <a class="carte don-carte" href="${ctx}/dons/detail?id=${d.id}">
          <img src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy">
          <div class="corps">
            <span class="titre"><c:out value="${d.titre}" /></span>
            <span class="small"><strong><c:out value="${d.gouvernorat.libelle}" /></strong> → <strong><c:out value="${d.beneficiaire.ville}" /></strong></span>
            <span class="small muted">${d.poidsKg} kg · avant le ${g:date(d.dateLimite)}</span>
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
