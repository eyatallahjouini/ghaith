<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Administration" />
<c:set var="menu" value="admin" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <h1>Tableau de bord</h1>
  <form method="post" action="${ctx}/admin/expirer">
    <input type="hidden" name="csrf" value="${csrf}">
    <button class="btn btn-secondaire btn-petit" type="submit" title="Normalement automatique, toutes les heures">Lancer l'expiration des dons</button>
  </form>
</div>

<div class="chiffres">
  <c:forEach var="e" items="${parStatut}">
    <a class="chiffre ${(e.key.name() == 'PROPOSE' or e.key.name() == 'LITIGE') and e.value > 0 ? 'alerte' : ''}"
       href="${ctx}/admin/dons?statut=${e.key}" style="text-decoration:none;color:inherit">
      <div class="valeur">${e.value}</div>
      <div class="libelle">${e.key.libelle}</div>
    </a>
  </c:forEach>
</div>

<div class="deux-colonnes">
  <div>
    <div class="carte">
      <h2>À valider (${fn:length(aValider)})</h2>
      <c:choose>
        <c:when test="${empty aValider}"><p class="muted">Rien à valider. 🎉</p></c:when>
        <c:otherwise>
          <div class="table-wrap"><table>
            <tr><th>Don</th><th>Donateur</th><th>Ville</th><th>Reçu le</th><th></th></tr>
            <c:forEach var="d" items="${aValider}">
              <tr>
                <td><c:out value="${d.titre}" /><div class="small muted">${d.categorie.libelle}</div></td>
                <td><c:out value="${d.donateur.nomComplet}" /></td>
                <td><c:out value="${d.gouvernorat.libelle}" /></td>
                <td class="small">${g:date(d.dateCreation)}</td>
                <td><a class="btn btn-petit" href="${ctx}/dons/detail?id=${d.id}">Examiner</a></td>
              </tr>
            </c:forEach>
          </table></div>
        </c:otherwise>
      </c:choose>
    </div>

    <c:if test="${not empty demandes}">
  <div class="carte">
    <h2>Demandes à étudier (${fn:length(demandes)})</h2>
    <c:forEach var="x" items="${demandes}">
      <p><a href="${ctx}/dons/detail?id=${x.don.id}"><c:out value="${x.don.titre}" /></a> · <c:out value="${x.demandeur.nomComplet}" /></p>
    </c:forEach>
  </div>
</c:if>
    <c:if test="${not empty litiges}">
      <div class="carte" style="border-color:var(--g-accent)">
        <h2>Litiges à traiter</h2>
        <c:forEach var="d" items="${litiges}">
          <p><a href="${ctx}/dons/detail?id=${d.id}"><c:out value="${d.titre}" /></a>
            <span class="small muted">· <c:out value="${d.gouvernorat.libelle}" /> · ${g:date(d.dateMaj)}</span></p>
        </c:forEach>
      </div>
    </c:if>
  </div>

  <div class="carte">
    <h2>Journal</h2>
    <ul class="journal">
      <c:forEach var="h" items="${journal}">
        <li>
          <span class="badge badge-${h.nouveauStatut.couleur}">${h.nouveauStatut.libelle}</span>
          <a href="${ctx}/dons/detail?id=${h.don.id}"><c:out value="${h.don.titre}" /></a>
          <div class="small"><c:out value="${h.acteur}" /></div>
          <div class="quand">${g:date(h.date)}</div>
        </li>
      </c:forEach>
    </ul>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
