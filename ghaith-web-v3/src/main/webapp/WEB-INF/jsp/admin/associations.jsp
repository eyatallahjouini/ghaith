<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Associations" />
<c:set var="menu" value="associations" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div><h1>Associations partenaires</h1><p class="sous">${fn:length(associations)} association(s) qui valident et suivent les bénéficiaires.</p></div>
</div>

<div class="deux-colonnes">
  <section class="carte sans-marge" data-reveal>
    <div class="table-wrap">
      <table>
        <tr><th>Association</th><th>Ville</th><th>Contact</th><th>Bénéf.</th><th>État</th><th></th></tr>
        <c:forEach var="a" items="${associations}">
          <tr>
            <td><strong><c:out value="${a.nom}" /></strong><div class="small muted"><c:out value="${a.description}" /></div></td>
            <td><c:out value="${a.ville}" /></td>
            <td class="small"><c:out value="${a.telephone}" /><br><span class="muted"><c:out value="${a.email}" /></span></td>
            <td><span class="pastille" style="background:var(--primary-100)">${fn:length(a.beneficiaires)}</span></td>
            <td><span class="badge ${a.active ? 'badge-ok' : 'badge-neutre'}">${a.active ? 'Active' : 'Inactive'}</span></td>
            <td style="white-space:nowrap">
              <a class="btn btn-secondaire btn-petit btn-icone anime" href="${ctx}/admin/associations?id=${a.id}" aria-label="Modifier ${fn:escapeXml(a.nom)}" title="Modifier"><svg class="ic trace"><use href="#i-modifier"/></svg></a>
              <form method="post" action="${ctx}/admin/associations" style="display:inline">
                <input type="hidden" name="csrf" value="${csrf}">
                <input type="hidden" name="action" value="activer">
                <input type="hidden" name="id" value="${a.id}">
                <button class="btn btn-secondaire btn-petit" type="submit">${a.active ? 'Désactiver' : 'Activer'}</button>
              </form>
            </td>
          </tr>
        </c:forEach>
      </table>
    </div>
  </section>

  <section class="carte ${empty edition ? '' : 'accent'}" data-reveal="droite">
    <div class="carte-tete"><h2><svg class="ic"><use href="#i-association"/></svg>${empty edition ? 'Nouvelle association' : 'Modifier l\'association'}</h2></div>
    <form method="post" action="${ctx}/admin/associations">
      <input type="hidden" name="csrf" value="${csrf}">
      <input type="hidden" name="action" value="enregistrer">
      <c:if test="${not empty edition}"><input type="hidden" name="id" value="${edition.id}"></c:if>
      <div class="champ"><label for="nom" class="obligatoire">Nom</label>
        <input type="text" id="nom" name="nom" required maxlength="120" value="<c:out value='${edition.nom}'/>"></div>
      <div class="champ"><label for="ville" class="obligatoire">Ville</label>
        <input type="text" id="ville" name="ville" required maxlength="60" value="<c:out value='${edition.ville}'/>"></div>
      <div class="champ"><label for="adresse">Adresse</label>
        <input type="text" id="adresse" name="adresse" maxlength="200" value="<c:out value='${edition.adresse}'/>"></div>
      <div class="ligne-champs">
        <div class="champ"><label for="telephone">Téléphone</label>
          <input type="tel" id="telephone" name="telephone" value="<c:out value='${edition.telephone}'/>"></div>
        <div class="champ"><label for="email">Email</label>
          <input type="email" id="email" name="email" value="<c:out value='${edition.email}'/>"></div>
      </div>
      <div class="champ"><label for="description">Description</label>
        <textarea id="description" name="description" maxlength="500"><c:out value="${edition.description}" /></textarea></div>
      <div class="actions">
        <button class="btn anime" type="submit"><svg class="ic saut"><use href="#i-ok"/></svg>Enregistrer</button>
        <c:if test="${not empty edition}"><a class="btn btn-fantome" href="${ctx}/admin/associations">Annuler</a></c:if>
      </div>
    </form>
  </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
