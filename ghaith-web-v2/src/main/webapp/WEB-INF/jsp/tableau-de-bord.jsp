<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mon espace" />
<c:set var="menu" value="accueil" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="bienvenue">
  <svg class="anneaux" viewBox="0 0 220 220" aria-hidden="true"><circle cx="110" cy="110" r="60"/><circle cx="110" cy="110" r="60"/><circle cx="110" cy="110" r="60"/></svg>
  <div>
    <h1>Bonjour <c:out value="${moi.prenom}" /> <span class="main-salut" aria-hidden="true">👋</span></h1>
    <p>Merci d'être là. Voici où en sont vos dons et vos missions aujourd'hui.</p>
  </div>
  <div class="actions">
    <a class="btn btn-grand anime" href="${ctx}/dons/nouveau"><svg class="ic tourne"><use href="#i-plus"/></svg>Déclarer un don</a>
    <a class="btn btn-grand btn-secondaire anime" href="${ctx}/missions"><svg class="ic roule"><use href="#i-camion"/></svg>Transporter</a>
    <a class="btn btn-grand btn-secondaire anime" href="${ctx}/demandes"><svg class="ic bat"><use href="#i-beneficiaire"/></svg>Recevoir un don</a>
  </div>
</section>

<c:forEach var="d" items="${aRecevoir}">
  <div class="alerte alerte-info"><svg class="ic"><use href="#i-beneficiaire"/></svg><span>Vous allez recevoir <strong><c:out value="${d.titre}" /></strong>.
    <a href="${ctx}/demandes#don-${d.id}">${d.statut == 'RECUPERE' or d.statut == 'LIVRE' ? 'Voir mon code de livraison' : 'Suivre'}</a></span></div>
</c:forEach>

<div class="chiffres">
  <a class="tuile anime" href="${ctx}/dons" data-reveal style="--i:0">
    <span class="tuile-ic"><svg class="ic saut"><use href="#i-don"/></svg></span>
    <div class="valeur" data-count="${fn:length(mesDons)}">${fn:length(mesDons)}</div><div class="libelle">derniers dons déclarés</div>
    <svg class="ic deco" aria-hidden="true"><use href="#i-don"/></svg></a>
  <a class="tuile anime" href="${ctx}/missions" data-reveal style="--i:1">
    <span class="tuile-ic"><svg class="ic roule"><use href="#i-camion"/></svg></span>
    <div class="valeur" data-count="${fn:length(missionsEnCours)}">${fn:length(missionsEnCours)}</div><div class="libelle">missions en cours</div>
    <svg class="ic deco" aria-hidden="true"><use href="#i-camion"/></svg></a>
  <a class="tuile anime ${nbDisponibles > 0 ? 'signal' : ''}" href="${ctx}/missions" data-reveal style="--i:2">
    <span class="tuile-ic"><svg class="ic saut"><use href="#i-colis"/></svg></span>
    <div class="valeur" data-count="${nbDisponibles}">${nbDisponibles}</div><div class="libelle">dons attendent un bénévole</div>
    <svg class="ic deco" aria-hidden="true"><use href="#i-colis"/></svg></a>
</div>

<div class="deux-colonnes">
  <div>
    <section class="carte" data-reveal>
      <div class="carte-tete"><h2><svg class="ic"><use href="#i-don"/></svg>Mes derniers dons</h2>
        <c:if test="${not empty mesDons}"><a class="btn btn-fantome btn-petit anime" href="${ctx}/dons">Tout voir<svg class="ic glisse-auto"><use href="#i-fleche"/></svg></a></c:if></div>
      <c:choose>
        <c:when test="${empty mesDons}">
          <div class="etat-vide"><svg class="ic ic-xl"><use href="#i-don"/></svg>
            <p>Vous n'avez encore rien donné.</p><a class="btn" href="${ctx}/dons/nouveau">Déclarer mon premier don</a></div>
        </c:when>
        <c:otherwise>
          <div class="table-wrap"><table>
            <tr><th>Don</th><th>Statut</th><th>Déclaré le</th></tr>
            <c:forEach var="d" items="${mesDons}">
              <tr>
                <td><div class="cellule-titre"><img class="vignette" src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy">
                  <a href="${ctx}/dons/detail?id=${d.id}"><c:out value="${d.titre}" /></a></div></td>
                <td><span class="badge s-${d.statut}">${d.statut.libelle}</span></td>
                <td class="small muted">${g:date(d.dateCreation)}</td>
              </tr>
            </c:forEach>
          </table></div>
        </c:otherwise>
      </c:choose>
    </section>

    <section class="carte" data-reveal>
      <div class="carte-tete"><h2><svg class="ic"><use href="#i-camion"/></svg>Mes missions en cours</h2></div>
      <c:choose>
        <c:when test="${empty moi.vehicules}">
          <div class="etat-vide"><svg class="ic ic-xl"><use href="#i-voiture"/></svg>
            <p>Vous avez un véhicule&nbsp;? Ajoutez-le pour transporter des dons.</p><a class="btn btn-secondaire" href="${ctx}/profil">Ajouter un véhicule</a></div>
        </c:when>
        <c:when test="${empty missionsEnCours}">
          <div class="etat-vide"><svg class="ic ic-xl"><use href="#i-camion"/></svg>
            <p>Aucune mission en cours.</p><a class="btn btn-secondaire" href="${ctx}/missions">Voir les dons à transporter</a></div>
        </c:when>
        <c:otherwise>
          <ul class="journal">
            <c:forEach var="m" items="${missionsEnCours}">
              <li><a href="${ctx}/missions/detail?id=${m.id}"><c:out value="${m.don.titre}" /></a>
                <span class="badge s-${m.don.statut}">${m.don.statut.libelle}</span>
                <div class="quand"><c:out value="${m.don.gouvernorat.libelle}" /></div></li>
            </c:forEach>
          </ul>
        </c:otherwise>
      </c:choose>
    </section>
  </div>

  <section class="carte" data-reveal="droite">
    <div class="carte-tete"><h2><svg class="ic cloche ${nbNotifs > 0 ? 'sonne' : ''}"><use href="#i-cloche"/></svg>Notifications</h2>
      <a class="btn btn-fantome btn-petit" href="${ctx}/notifications">Tout voir</a></div>
    <c:choose>
      <c:when test="${empty notifications}"><div class="etat-vide"><svg class="ic ic-xl"><use href="#i-cloche"/></svg><p>Rien de nouveau.</p></div></c:when>
      <c:otherwise>
        <ul class="journal">
          <c:forEach var="n" items="${notifications}">
            <li class="${n.lue ? '' : 'non-lu'}">
              <a href="${ctx}/notifications/ouvrir?id=${n.id}" style="${n.lue ? 'color:inherit;font-weight:400' : 'font-weight:600'}"><c:out value="${n.message}" /></a>
              <div class="quand">${g:date(n.dateCreation)}</div>
            </li>
          </c:forEach>
        </ul>
      </c:otherwise>
    </c:choose>
  </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
