<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Missions" />
<c:set var="menu" value="missions" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div><h1>Missions de transport</h1><p class="sous">Les dons du gouvernorat de <strong>${moi.gouvernorat.libelle}</strong>
    (modifiable dans <a href="${ctx}/profil">votre profil</a>) : apportez-les à une famille.</p></div>
</div>

<c:if test="${moi.suspendu}">
  <div class="alerte alerte-erreur"><svg class="ic"><use href="#i-alerte"/></svg><span><strong>Compte transporteur suspendu.</strong>
    Un bénéficiaire a signalé un problème sur une de vos livraisons&nbsp;: vous ne pouvez pas accepter de nouvelle mission
    tant que l'administrateur n'a pas clos le litige.</span></div>
</c:if>

<c:if test="${empty vehicules}">
  <div class="alerte alerte-info"><svg class="ic"><use href="#i-voiture"/></svg><span>Pour accepter une mission, <a href="${ctx}/profil">ajoutez un véhicule</a> à votre profil.</span></div>
</c:if>

<c:if test="${not empty enCours}">
  <section class="carte sans-marge" data-reveal>
    <div class="carte-tete" style="padding:20px 24px 0"><h2><svg class="ic"><use href="#i-camion"/></svg>Mes missions en cours</h2></div>
    <div class="table-wrap"><table>
      <tr><th>Don</th><th>Statut</th><th>Récupération</th><th>Destination</th><th></th></tr>
      <c:forEach var="m" items="${enCours}">
        <tr>
          <td><div class="cellule-titre"><img class="vignette" src="${ctx}/photo/don?id=${m.don.id}" alt="" loading="lazy"><strong><c:out value="${m.don.titre}" /></strong></div></td>
          <td><span class="badge s-${m.don.statut}">${m.don.statut.libelle}</span></td>
          <td class="small"><c:out value="${m.don.adresseRecuperation}" />, <c:out value="${m.don.gouvernorat.libelle}" /></td>
          <td class="small"><c:out value="${empty m.don.beneficiaire ? m.don.association.nom : m.don.beneficiaire.nom}" /><c:if test="${not empty m.don.beneficiaire}">, <c:out value="${m.don.beneficiaire.ville}" /></c:if></td>
          <td><a class="btn btn-petit anime" href="${ctx}/missions/detail?id=${m.id}">Suivre<svg class="ic glisse-auto"><use href="#i-fleche"/></svg></a></td>
        </tr>
      </c:forEach>
    </table></div>
  </section>
</c:if>

<h2 style="margin:8px 0 16px">Dons qui attendent un bénévole <span class="pastille">${fn:length(disponibles)}</span></h2>
<c:choose>
  <c:when test="${empty disponibles}">
    <div class="carte etat-vide"><svg class="ic ic-xl"><use href="#i-camion"/></svg>
      <p>Aucun don à transporter pour le moment dans le gouvernorat de ${moi.gouvernorat.libelle}.</p></div>
  </c:when>
  <c:otherwise>
    <div class="grille">
      <c:forEach var="d" items="${disponibles}" varStatus="i">
        <a class="don-carte" href="${ctx}/dons/detail?id=${d.id}" data-reveal style="--i:${i.index % 6}">
          <div class="media"><img src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy">
            <span class="badge s-${d.statut}">${d.statut.libelle}</span></div>
          <div class="corps">
            <span class="titre"><c:out value="${d.titre}" /></span>
            <span class="small"><strong><c:out value="${d.gouvernorat.libelle}" /></strong> → <strong><c:out value="${d.beneficiaire.ville}" /></strong></span>
            <span class="meta">
              <span><svg class="ic"><use href="#i-colis"/></svg>${d.poidsKg}&nbsp;kg</span>
              <span><svg class="ic"><use href="#i-horloge"/></svg>avant le ${g:date(d.dateLimite)}</span>
            </span>
          </div>
          <span class="aller" aria-hidden="true"><svg class="ic"><use href="#i-fleche"/></svg></span>
        </a>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>

<c:if test="${not empty terminees}">
  <section class="carte sans-marge" style="margin-top:32px" data-reveal>
    <div class="carte-tete" style="padding:20px 24px 0"><h2><svg class="ic"><use href="#i-horloge"/></svg>Historique de mes missions</h2></div>
    <div class="table-wrap"><table>
      <tr><th>Don</th><th>Mission</th><th>Statut du don</th><th>Acceptée le</th></tr>
      <c:forEach var="m" items="${terminees}">
        <tr>
          <td><a href="${ctx}/missions/detail?id=${m.id}"><c:out value="${m.don.titre}" /></a></td>
          <td>${m.statut.libelle}</td>
          <td><span class="badge s-${m.don.statut}">${m.don.statut.libelle}</span></td>
          <td class="small muted">${g:date(m.dateAcceptation)}</td>
        </tr>
      </c:forEach>
    </table></div>
  </section>
</c:if>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
