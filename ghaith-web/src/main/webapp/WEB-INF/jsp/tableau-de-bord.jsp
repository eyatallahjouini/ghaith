<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mon espace" />
<c:set var="menu" value="accueil" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <h1>Bonjour <c:out value="${moi.prenom}" /> 👋</h1>
  <a class="btn" href="${ctx}/dons/nouveau">+ Déclarer un don</a>
</div>

<div class="chiffres">
  <div class="chiffre"><div class="valeur">${fn:length(mesDons)}</div><div class="libelle">derniers dons déclarés</div></div>
  <div class="chiffre"><div class="valeur">${fn:length(missionsEnCours)}</div><div class="libelle">missions en cours</div></div>
  <div class="chiffre ${nbDisponibles > 0 ? 'alerte' : ''}"><div class="valeur">${nbDisponibles}</div><div class="libelle">dons attendent un bénévole</div></div>
</div>

<div class="deux-colonnes">
  <div>
    <div class="carte">
      <h2>Mes derniers dons</h2>
      <c:choose>
        <c:when test="${empty mesDons}">
          <p class="vide">Vous n'avez encore rien donné. <a href="${ctx}/dons/nouveau">Déclarer mon premier don</a></p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap"><table>
            <tr><th>Don</th><th>Statut</th><th>Déclaré le</th></tr>
            <c:forEach var="d" items="${mesDons}">
              <tr>
                <td><a href="${ctx}/dons/detail?id=${d.id}"><c:out value="${d.titre}" /></a></td>
                <td><span class="badge badge-${d.statut.couleur}">${d.statut.libelle}</span></td>
                <td class="small">${g:date(d.dateCreation)}</td>
              </tr>
            </c:forEach>
          </table></div>
          <p class="small" style="margin-top:10px"><a href="${ctx}/dons">Voir tous mes dons</a></p>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="carte">
      <h2>Mes missions en cours</h2>
      <c:choose>
        <c:when test="${empty moi.vehicules}">
          <p class="muted">Vous avez un véhicule ? <a href="${ctx}/profil">Ajoutez-le</a> pour transporter des dons.</p>
        </c:when>
        <c:when test="${empty missionsEnCours}">
          <p class="muted">Aucune mission en cours. <a href="${ctx}/missions">Voir les dons à transporter</a></p>
        </c:when>
        <c:otherwise>
          <c:forEach var="m" items="${missionsEnCours}">
            <p><a href="${ctx}/missions/detail?id=${m.id}"><c:out value="${m.don.titre}" /></a>
              <span class="badge badge-${m.don.statut.couleur}">${m.don.statut.libelle}</span>
              <span class="small muted">· <c:out value="${m.don.gouvernorat.libelle}" /></span></p>
          </c:forEach>
        </c:otherwise>
      </c:choose>
    </div>
  </div>

  <div class="carte">
    <h2>Notifications</h2>
    <c:choose>
      <c:when test="${empty notifications}"><p class="muted">Rien de nouveau.</p></c:when>
      <c:otherwise>
        <ul class="journal">
          <c:forEach var="n" items="${notifications}">
            <li>
              <a href="${ctx}/notifications/ouvrir?id=${n.id}" style="${n.lue ? 'color:inherit' : 'font-weight:600'}"><c:out value="${n.message}" /></a>
              <div class="quand">${g:date(n.dateCreation)}</div>
            </li>
          </c:forEach>
        </ul>
      </c:otherwise>
    </c:choose>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
