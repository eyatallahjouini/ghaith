<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Administration" />
<c:set var="menu" value="admin" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="bienvenue">
  <svg class="anneaux" viewBox="0 0 220 220" aria-hidden="true"><circle cx="110" cy="110" r="60"/><circle cx="110" cy="110" r="60"/><circle cx="110" cy="110" r="60"/></svg>
  <div>
    <h1>Tableau de bord</h1>
    <p><c:choose><c:when test="${empty aValider}">Rien à valider pour l'instant. Tout circule&nbsp;!</c:when>
      <c:otherwise><strong>${fn:length(aValider)}</strong> don(s) attendent votre validation.</c:otherwise></c:choose></p>
  </div>
  <form method="post" action="${ctx}/admin/expirer">
    <input type="hidden" name="csrf" value="${csrf}">
    <button class="btn btn-secondaire anime" type="submit" title="Normalement automatique, toutes les heures"><svg class="ic tourne"><use href="#i-horloge"/></svg>Lancer l'expiration des dons</button>
  </form>
</section>

<div class="chiffres" style="grid-template-columns:repeat(auto-fit,minmax(108px,1fr))">
  <c:forEach var="e" items="${parStatut}" varStatus="i">
    <a class="tuile st-bar s-${e.key} ${(e.key.name() == 'PROPOSE' or e.key.name() == 'LITIGE') and e.value > 0 ? 'signal' : ''}"
       href="${ctx}/admin/dons?statut=${e.key}" data-reveal style="--i:${i.index}">
      <div class="valeur" data-count="${e.value}">${e.value}</div>
      <div class="libelle"><span class="badge s-${e.key}">${e.key.libelle}</span></div>
    </a>
  </c:forEach>
</div>

<div class="deux-colonnes">
  <div>
    <section class="carte sans-marge" data-reveal>
      <div class="carte-tete" style="padding:20px 24px 0"><h2><svg class="ic"><use href="#i-bouclier"/></svg>À valider <span class="pastille">${fn:length(aValider)}</span></h2></div>
      <c:choose>
        <c:when test="${empty aValider}"><div class="etat-vide"><svg class="ic ic-xl"><use href="#i-ok"/></svg><p>Rien à valider. 🎉</p></div></c:when>
        <c:otherwise>
          <div class="table-wrap"><table>
            <tr><th>Don</th><th>Donateur</th><th>Ville</th><th>Reçu le</th><th></th></tr>
            <c:forEach var="d" items="${aValider}">
              <tr>
                <td><div class="cellule-titre"><img class="vignette" src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy">
                  <div><strong><c:out value="${d.titre}" /></strong><div class="small muted">${d.categorie.libelle}</div></div></div></td>
                <td><c:out value="${d.donateur.nomComplet}" /></td>
                <td><c:out value="${d.gouvernorat.libelle}" /></td>
                <td class="small muted">${g:date(d.dateCreation)}</td>
                <td><a class="btn btn-petit anime" href="${ctx}/dons/detail?id=${d.id}">Examiner<svg class="ic glisse-auto"><use href="#i-fleche"/></svg></a></td>
              </tr>
            </c:forEach>
          </table></div>
        </c:otherwise>
      </c:choose>
    </section>

    <c:if test="${not empty demandes}">
      <section class="carte accent" data-reveal>
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-beneficiaire"/></svg>Demandes à étudier <span class="pastille">${fn:length(demandes)}</span></h2></div>
        <ul class="journal">
          <c:forEach var="x" items="${demandes}">
            <li><a href="${ctx}/dons/detail?id=${x.don.id}"><c:out value="${x.don.titre}" /></a>
              <div class="quand"><c:out value="${x.demandeur.nomComplet}" /> · ${g:date(x.dateCreation)}</div></li>
          </c:forEach>
        </ul>
      </section>
    </c:if>

    <c:if test="${not empty litiges}">
      <section class="carte accent" data-reveal>
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-alerte"/></svg>Litiges à traiter</h2></div>
        <ul class="journal">
          <c:forEach var="d" items="${litiges}">
            <li><a href="${ctx}/dons/detail?id=${d.id}"><c:out value="${d.titre}" /></a>
              <div class="quand"><c:out value="${d.gouvernorat.libelle}" /> · ${g:date(d.dateMaj)}</div></li>
          </c:forEach>
        </ul>
      </section>
    </c:if>
  </div>

  <section class="carte" data-reveal="droite">
    <div class="carte-tete"><h2><svg class="ic"><use href="#i-horloge"/></svg>Journal</h2></div>
    <ul class="journal" style="max-height:640px;overflow-y:auto;padding-right:6px">
      <c:forEach var="h" items="${journal}">
        <li>
          <span class="badge s-${h.nouveauStatut}">${h.nouveauStatut.libelle}</span>
          <a href="${ctx}/dons/detail?id=${h.don.id}"><c:out value="${h.don.titre}" /></a>
          <div class="small muted"><c:out value="${h.acteur}" /></div>
          <div class="quand">${g:date(h.date)}</div>
        </li>
      </c:forEach>
    </ul>
  </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
