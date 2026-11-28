<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Statistiques" />
<c:set var="menu" value="stats" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div>
    <h1>Statistiques</h1>
    <p class="small muted" style="margin:0">Calculées par le service Spring Boot indépendant
      (<a href="<c:out value='${serviceUrl}'/>/api/stats/resume" target="_blank" rel="noopener"><c:out value="${serviceUrl}" /></a>), en lecture seule sur la même base.</p>
  </div>
</div>

<c:choose>
  <c:when test="${not serviceDisponible}">
    <div class="alerte alerte-erreur">
      Le service de statistiques ne répond pas. Lancez-le avec <code>mvn spring-boot:run</code> dans le dossier
      <code>ghaith-stats</code>, puis rechargez la page.
    </div>
  </c:when>
  <c:otherwise>
    <div class="chiffres">
      <div class="chiffre"><div class="valeur">${resume.totalDons}</div><div class="libelle">dons déclarés</div></div>
      <div class="chiffre"><div class="valeur">${resume.donsConfirmes}</div><div class="libelle">livraisons confirmées</div></div>
      <div class="chiffre"><div class="valeur">${resume.tauxConfirmation}&nbsp;%</div><div class="libelle">des dons traités arrivent à destination</div></div>
      <div class="chiffre"><div class="valeur">${resume.benevolesActifs}</div><div class="libelle">bénévoles ayant livré</div></div>
      <div class="chiffre"><div class="valeur">${resume.delaiMoyenHeures}&nbsp;h</div><div class="libelle">délai moyen déclaration → confirmation</div></div>
    </div>

    <div class="deux-colonnes" style="grid-template-columns:1fr 1fr">
      <div class="carte">
        <h2>Dons par statut</h2>
        <c:set var="max" value="1" />
        <c:forEach var="l" items="${parStatut}"><c:if test="${l.nombre > max}"><c:set var="max" value="${l.nombre}" /></c:if></c:forEach>
        <c:forEach var="l" items="${parStatut}">
          <div class="barre">
            <span>${l.libelle}</span>
            <span class="piste"><span class="rempli" style="display:block;width:${l.nombre * 100 / max}%"></span></span>
            <strong>${l.nombre}</strong>
          </div>
        </c:forEach>
      </div>

      <div class="carte">
        <h2>Top bénévoles</h2>
        <c:choose>
          <c:when test="${empty topTransporteurs}"><p class="muted">Aucune livraison confirmée pour l'instant.</p></c:when>
          <c:otherwise>
            <c:set var="maxT" value="${topTransporteurs[0].livraisons}" />
            <c:forEach var="t" items="${topTransporteurs}" varStatus="i">
              <div class="barre">
                <span>${i.count}. <c:out value="${t.nom}" /> <span class="small muted"><c:out value="${fn:replace(t.gouvernorat, '_', ' ')}" /></span></span>
                <span class="piste"><span class="rempli accent" style="display:block;width:${t.livraisons * 100 / maxT}%"></span></span>
                <strong>${t.livraisons}</strong>
              </div>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </div>
    </div>

    <div class="carte">
      <div class="entete-page" style="margin-bottom:10px">
        <h2 style="margin:0">Dons livrés par association et par mois</h2>
        <form class="filtres" method="get" action="${ctx}/admin/statistiques">
          <select name="mois" onchange="this.form.submit()" aria-label="Période">
            <option value="6" ${mois == 6 ? 'selected' : ''}>6 derniers mois</option>
            <option value="12" ${mois == 12 ? 'selected' : ''}>12 derniers mois</option>
            <option value="24" ${mois == 24 ? 'selected' : ''}>24 derniers mois</option>
          </select>
        </form>
      </div>
      <div class="table-wrap">
        <table>
          <tr>
            <th>Association</th>
            <c:forEach var="m" items="${parAssociation.mois}"><th style="text-align:center">${m}</th></c:forEach>
            <th style="text-align:center">Total</th>
          </tr>
          <c:forEach var="a" items="${parAssociation.associations}">
            <tr>
              <td><c:out value="${a.nom}" /> <span class="small muted"><c:out value="${a.ville}" /></span></td>
              <c:forEach var="n" items="${a.parMois}">
                <td style="text-align:center;${n > 0 ? 'background:#e3f3f4;font-weight:600' : 'color:#9aa9ae'}">${n}</td>
              </c:forEach>
              <td style="text-align:center"><strong>${a.total}</strong></td>
            </tr>
          </c:forEach>
        </table>
      </div>
      <p class="small muted" style="margin-top:10px">Un don compte comme livré quand le bénéficiaire a confirmé la réception (statut Confirmé), au mois de la confirmation.</p>
    </div>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
