<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Dons" />
<c:set var="menu" value="dons" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Tous les dons</h1>

<form class="carte filtres" method="get" action="${ctx}/admin/dons">
  <div class="champ">
    <label for="q" class="small">Recherche</label>
    <input type="search" id="q" name="q" value="<c:out value='${param.q}'/>" placeholder="Titre, description, donateur">
  </div>
  <div class="champ">
    <label for="statut" class="small">Statut</label>
    <select id="statut" name="statut">
      <option value="">Tous</option>
      <c:forEach var="st" items="${statuts}"><option value="${st}" ${param.statut == st.name() ? 'selected' : ''}>${st.libelle}</option></c:forEach>
    </select>
  </div>
  <div class="champ">
    <label for="categorie" class="small">Catégorie</label>
    <select id="categorie" name="categorie">
      <option value="">Toutes</option>
      <c:forEach var="cat" items="${categories}"><option value="${cat}" ${param.categorie == cat.name() ? 'selected' : ''}>${cat.libelle}</option></c:forEach>
    </select>
  </div>
  <div class="champ">
    <label for="gouvernorat" class="small">Gouvernorat</label>
    <select id="gouvernorat" name="gouvernorat">
      <option value="">Tous</option>
      <c:forEach var="gv" items="${gouvernorats}"><option value="${gv}" ${param.gouvernorat == gv.name() ? 'selected' : ''}>${gv.libelle}</option></c:forEach>
    </select>
  </div>
  <button class="btn" type="submit">Filtrer</button>
  <a class="btn btn-secondaire" href="${ctx}/admin/dons">Réinitialiser</a>
</form>

<p class="small muted">${fn:length(dons)} résultat(s)</p>
<div class="table-wrap carte" style="padding:0">
  <table>
    <tr><th>N°</th><th>Don</th><th>Statut</th><th>Donateur</th><th>Gouvernorat</th><th>Association</th><th>Déclaré le</th></tr>
    <c:forEach var="d" items="${dons}">
      <tr>
        <td class="small">${d.id}</td>
        <td><a href="${ctx}/dons/detail?id=${d.id}"><c:out value="${d.titre}" /></a><div class="small muted">${d.categorie.libelle}</div></td>
        <td><span class="badge badge-${d.statut.couleur}">${d.statut.libelle}</span></td>
        <td><c:out value="${d.donateur.nomComplet}" /></td>
        <td><c:out value="${d.gouvernorat.libelle}" /></td>
        <td class="small"><c:out value="${empty d.association ? '-' : d.association.nom}" /></td>
        <td class="small">${g:date(d.dateCreation)}</td>
      </tr>
    </c:forEach>
    <c:if test="${empty dons}"><tr><td colspan="7" class="vide">Aucun don ne correspond.</td></tr></c:if>
  </table>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
