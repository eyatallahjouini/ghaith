<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Statistiques" />
<c:set var="menu" value="stats" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div>
    <h1>Statistiques</h1>
    <p class="sous">Calculées par le service Spring Boot indépendant
      (<a href="<c:out value='${serviceUrl}'/>/api/stats/resume" target="_blank" rel="noopener"><c:out value="${serviceUrl}" /></a>), en lecture seule sur la même base.</p>
  </div>
</div>

<c:choose>
  <c:when test="${not serviceDisponible}">
    <div class="carte etat-vide">
      <svg class="ic ic-xl"><use href="#i-stats"/></svg>
      <h2>Le service de statistiques ne répond pas</h2>
      <p>Lancez-le avec <code>mvn spring-boot:run</code> dans le dossier <code>ghaith-stats</code>, puis rechargez la page.</p>
      <a class="btn" href="${ctx}/admin/statistiques">Recharger</a>
    </div>
  </c:when>
  <c:otherwise>
    <div class="chiffres">
      <div class="tuile" data-reveal style="--i:0"><span class="tuile-ic"><svg class="ic"><use href="#i-don"/></svg></span>
        <div class="valeur" data-count="${resume.totalDons}">${resume.totalDons}</div><div class="libelle">dons déclarés</div></div>
      <div class="tuile" data-reveal style="--i:1"><span class="tuile-ic"><svg class="ic"><use href="#i-ok"/></svg></span>
        <div class="valeur" data-count="${resume.donsConfirmes}">${resume.donsConfirmes}</div><div class="libelle">livraisons confirmées</div></div>
      <div class="tuile" data-reveal style="--i:2"><span class="tuile-ic"><svg class="ic"><use href="#i-etincelle"/></svg></span>
        <div class="valeur"><span data-count="${resume.tauxConfirmation}">${resume.tauxConfirmation}</span>&nbsp;%</div><div class="libelle">des dons traités arrivent à destination</div></div>
      <div class="tuile" data-reveal style="--i:3"><span class="tuile-ic"><svg class="ic"><use href="#i-camion"/></svg></span>
        <div class="valeur" data-count="${resume.benevolesActifs}">${resume.benevolesActifs}</div><div class="libelle">bénévoles ayant livré</div></div>
      <div class="tuile" data-reveal style="--i:4"><span class="tuile-ic"><svg class="ic"><use href="#i-horloge"/></svg></span>
        <div class="valeur"><span data-count="${resume.delaiMoyenHeures}">${resume.delaiMoyenHeures}</span>&nbsp;h</div><div class="libelle">délai moyen déclaration → confirmation</div></div>
    </div>

    <div class="deux-egales">
      <section class="carte" data-reveal>
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-stats"/></svg>Dons par statut</h2></div>
        <c:set var="max" value="1" />
        <c:forEach var="l" items="${parStatut}"><c:if test="${l.nombre > max}"><c:set var="max" value="${l.nombre}" /></c:if></c:forEach>
        <c:forEach var="l" items="${parStatut}">
          <div class="barre">
            <span>${l.libelle}</span>
            <span class="piste"><span class="rempli" data-largeur="${l.nombre * 100 / max}"></span></span>
            <strong>${l.nombre}</strong>
          </div>
        </c:forEach>
      </section>

      <section class="carte" data-reveal="droite">
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-camion"/></svg>Top bénévoles</h2></div>
        <c:choose>
          <c:when test="${empty topTransporteurs}"><p class="muted">Aucune livraison confirmée pour l'instant.</p></c:when>
          <c:otherwise>
            <c:set var="maxT" value="${topTransporteurs[0].livraisons}" />
            <c:forEach var="t" items="${topTransporteurs}" varStatus="i">
              <div class="barre">
                <span>${i.count}. <c:out value="${t.nom}" /> <span class="small muted"><c:out value="${fn:replace(t.gouvernorat, '_', ' ')}" /></span></span>
                <span class="piste"><span class="rempli accent" data-largeur="${t.livraisons * 100 / maxT}"></span></span>
                <strong>${t.livraisons}</strong>
              </div>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </section>
    </div>

    <section class="carte" data-reveal>
      <div class="carte-tete">
        <h2><svg class="ic"><use href="#i-calendrier"/></svg>Dons livrés par association et par mois</h2>
        <form class="filtres" method="get" action="${ctx}/admin/statistiques">
          <select name="mois" onchange="this.form.submit()" aria-label="Période" style="min-width:190px">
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
                <td class="chaleur ${n > 0 ? 'plein' : 'zero'}">${n}</td>
              </c:forEach>
              <td style="text-align:center"><strong>${a.total}</strong></td>
            </tr>
          </c:forEach>
        </table>
      </div>
      <p class="small muted" style="margin:12px 0 0">Un don compte comme livré quand le bénéficiaire a confirmé la réception (statut Confirmé), au mois de la confirmation.</p>
    </section>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
