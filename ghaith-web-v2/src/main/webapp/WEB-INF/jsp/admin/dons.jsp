<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Dons" />
<c:set var="menu" value="dons" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div><h1>Tous les dons</h1><p class="sous">${fn:length(dons)} résultat(s)</p></div>
</div>

<form class="carte filtres" method="get" action="${ctx}/admin/dons" role="search" data-reveal>
  <div class="champ" style="flex:2 1 220px">
    <label for="q">Recherche</label>
    <div class="champ-ic"><svg class="ic"><use href="#i-recherche"/></svg>
      <input type="search" id="q" name="q" value="<c:out value='${param.q}'/>" placeholder="Titre, description, donateur"></div>
  </div>
  <div class="champ">
    <label for="statut">Statut</label>
    <select id="statut" name="statut">
      <option value="">Tous</option>
      <c:forEach var="st" items="${statuts}"><option value="${st}" ${param.statut == st.name() ? 'selected' : ''}>${st.libelle}</option></c:forEach>
    </select>
  </div>
  <div class="champ">
    <label for="categorie">Catégorie</label>
    <select id="categorie" name="categorie">
      <option value="">Toutes</option>
      <c:forEach var="cat" items="${categories}"><option value="${cat}" ${param.categorie == cat.name() ? 'selected' : ''}>${cat.libelle}</option></c:forEach>
    </select>
  </div>
  <div class="champ">
    <label for="gouvernorat">Gouvernorat</label>
    <select id="gouvernorat" name="gouvernorat">
      <option value="">Tous</option>
      <c:forEach var="gv" items="${gouvernorats}"><option value="${gv}" ${param.gouvernorat == gv.name() ? 'selected' : ''}>${gv.libelle}</option></c:forEach>
    </select>
  </div>
  <div class="actions">
    <button class="btn anime" type="submit"><svg class="ic saut"><use href="#i-filtre"/></svg>Filtrer</button>
    <a class="btn btn-fantome" href="${ctx}/admin/dons">Réinitialiser</a>
  </div>
</form>

<section class="carte sans-marge" data-reveal>
  <div class="table-wrap">
    <table>
      <tr><th>N°</th><th>Don</th><th>Statut</th><th>Donateur</th><th>Gouvernorat</th><th>Association</th><th>Déclaré le</th></tr>
      <c:forEach var="d" items="${dons}">
        <tr>
          <td class="num-col small">${d.id}</td>
          <td><div class="cellule-titre"><img class="vignette" src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy">
            <div><a href="${ctx}/dons/detail?id=${d.id}"><c:out value="${d.titre}" /></a><div class="small muted">${d.categorie.libelle}</div></div></div></td>
          <td><span class="badge s-${d.statut}">${d.statut.libelle}</span></td>
          <td><c:out value="${d.donateur.nomComplet}" /></td>
          <td><c:out value="${d.gouvernorat.libelle}" /></td>
          <td class="small"><c:out value="${empty d.association ? '-' : d.association.nom}" /></td>
          <td class="small muted">${g:date(d.dateCreation)}</td>
        </tr>
      </c:forEach>
      <c:if test="${empty dons}"><tr><td colspan="7" class="vide">Aucun don ne correspond.</td></tr></c:if>
    </table>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
