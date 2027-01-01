<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Bénéficiaires" />
<c:set var="menu" value="beneficiaires" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Bénéficiaires</h1>
<p class="muted">Ceux qui ont un compte suivent leurs dons sur le site. Pour les autres, envoyez leur <strong>lien secret</strong>
  personnel. Si un lien a été partagé par erreur, générez-en un nouveau : l'ancien cesse de fonctionner.</p>

<div class="deux-colonnes">
  <div class="table-wrap carte" style="padding:0">
    <table>
      <tr><th>Bénéficiaire</th><th>Association</th><th>Lien secret</th><th></th></tr>
      <c:forEach var="b" items="${beneficiaires}">
        <c:set var="lien" value="${baseUrl}/beneficiaire?t=${b.token}" />
        <tr>
          <td><strong><c:out value="${b.nom}" /></strong>
            <div class="small muted"><c:out value="${b.adresse}" />, <c:out value="${b.ville}" /> · <c:out value="${b.telephone}" /></div>
              <c:if test="${not empty b.utilisateur}"><div class="small">Compte&nbsp;: <c:out value="${b.utilisateur.email}" /></div></c:if></td>
          <td class="small"><c:out value="${b.association.nom}" /></td>
          <td><a class="small" href="<c:out value='${lien}'/>" target="_blank" rel="noopener">Ouvrir</a>
            <button class="btn btn-secondaire btn-petit" type="button" onclick="navigator.clipboard.writeText(this.dataset.lien);this.textContent='Copié ✓'"
                    data-lien="<c:out value='${lien}'/>">Copier</button></td>
          <td>
            <form method="post" action="${ctx}/admin/beneficiaires" onsubmit="return confirm('Générer un nouveau lien ? L\'ancien ne marchera plus.')">
              <input type="hidden" name="csrf" value="${csrf}">
              <input type="hidden" name="action" value="regenerer">
              <input type="hidden" name="id" value="${b.id}">
              <button class="btn btn-secondaire btn-petit" type="submit">Nouveau lien</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </table>
  </div>

  <div class="carte">
    <h2>Ajouter un bénéficiaire</h2>
    <form method="post" action="${ctx}/admin/beneficiaires">
      <input type="hidden" name="csrf" value="${csrf}">
      <input type="hidden" name="action" value="ajouter">
      <div class="champ"><label for="associationId" class="obligatoire">Association qui le suit</label>
        <select id="associationId" name="associationId" required>
          <c:forEach var="a" items="${associations}"><option value="${a.id}"><c:out value="${a.nom}" /></option></c:forEach>
        </select></div>
      <div class="champ"><label for="nom" class="obligatoire">Nom (personne, famille ou structure)</label>
        <input type="text" id="nom" name="nom" required maxlength="120"></div>
      <div class="champ"><label for="telephone">Téléphone</label>
        <input type="tel" id="telephone" name="telephone"></div>
      <div class="champ"><label for="adresse">Adresse</label>
        <input type="text" id="adresse" name="adresse" maxlength="200"></div>
      <div class="champ"><label for="ville" class="obligatoire">Ville</label>
        <input type="text" id="ville" name="ville" required maxlength="60"></div>
      <button class="btn" type="submit">Ajouter</button>
    </form>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
