<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Comptes" />
<c:set var="menu" value="utilisateurs" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div><h1>Comptes utilisateurs</h1><p class="sous">${fn:length(utilisateurs)} compte(s)</p></div>
</div>

<section class="carte sans-marge" data-reveal>
  <div class="table-wrap">
    <table>
      <tr><th>Nom</th><th>Email</th><th>Téléphone</th><th>Gouvernorat</th><th>Profil</th><th>Véhicules</th><th>État</th><th></th></tr>
      <c:forEach var="x" items="${utilisateurs}">
        <tr>
          <td><div class="cellule-titre"><span class="avatar" style="width:34px;height:34px;font-size:.8rem" aria-hidden="true"><span><c:out value="${fn:substring(x.prenom,0,1)}${fn:substring(x.nom,0,1)}" /></span></span>
            <strong><c:out value="${x.nomComplet}" /></strong></div></td>
          <td class="small"><c:out value="${x.email}" /></td>
          <td class="small"><c:out value="${x.telephone}" /></td>
          <td><c:out value="${x.gouvernorat.libelle}" /></td>
          <td><span class="badge ${x.admin ? 'badge-ko' : 'badge-info'}">${x.role.libelle}</span></td>
          <td class="small"><c:forEach var="v" items="${x.vehicules}"><c:if test="${v.actif}">${v.type.libelle} ${v.capaciteKg}&nbsp;kg </c:if></c:forEach></td>
          <td><span class="badge ${x.actif ? 'badge-ok' : 'badge-neutre'}">${x.actif ? 'Actif' : 'Désactivé'}</span>
            <c:if test="${x.suspendu}"><span class="badge badge-ko" title="Litige en cours sur une de ses livraisons">Suspendu</span></c:if></td>
          <td>
            <c:if test="${x.id != moi.id}">
              <form method="post" action="${ctx}/admin/utilisateurs">
                <input type="hidden" name="csrf" value="${csrf}">
                <input type="hidden" name="id" value="${x.id}">
                <button class="btn btn-secondaire btn-petit" type="submit">${x.actif ? 'Désactiver' : 'Réactiver'}</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
    </table>
  </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
