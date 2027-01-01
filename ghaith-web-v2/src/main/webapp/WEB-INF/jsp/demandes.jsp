<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Recevoir un don" />
<c:set var="menu" value="demandes" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div><h1>Recevoir un don</h1><p class="sous">Demandez un don du gouvernorat de <strong>${moi.gouvernorat.libelle}</strong>.
    L'administrateur étudie chaque demande avec l'association.</p></div>
</div>

<c:set var="urlPhoto" value="${ctx}/photo?id=" />
<c:set var="urlQr" value="${ctx}/demandes/qr?id=" />
<c:set var="urlProbleme" value="${ctx}/demandes/probleme" />
<c:if test="${not empty aRecevoir}">
  <h2 style="margin:8px 0 16px">Mes dons à recevoir</h2>
  <c:forEach var="d" items="${aRecevoir}">
    <%@ include file="/WEB-INF/jspf/don-recu.jspf" %>
  </c:forEach>
</c:if>

<c:if test="${not empty demandes}">
  <section class="carte sans-marge">
    <div class="carte-tete" style="padding:20px 24px 0"><h2><svg class="ic"><use href="#i-horloge"/></svg>Mes demandes</h2></div>
    <div class="table-wrap"><table>
      <tr><th>Don</th><th>Réponse</th><th>Envoyée le</th></tr>
      <c:forEach var="x" items="${demandes}">
        <tr>
          <td><strong><c:out value="${x.don.titre}" /></strong></td>
          <td><span class="badge ${x.statut == 'ACCEPTEE' ? 's-CONFIRME' : (x.statut == 'REFUSEE' ? 's-REFUSE' : 's-PROPOSE')} sans-point">${x.statut.libelle}</span>
            <c:if test="${not empty x.motifRefus}"><div class="small muted"><c:out value="${x.motifRefus}" /></div></c:if></td>
          <td class="small muted">${g:date(x.dateCreation)}</td>
        </tr>
      </c:forEach>
    </table></div>
  </section>
</c:if>

<h2 style="margin:24px 0 16px">Dons disponibles <span class="pastille">${fn:length(disponibles)}</span></h2>
<c:choose>
  <c:when test="${empty disponibles}">
    <div class="carte etat-vide"><svg class="ic ic-xl"><use href="#i-colis"/></svg><p>Aucun don à demander pour le moment dans le gouvernorat de ${moi.gouvernorat.libelle}.</p></div>
  </c:when>
  <c:otherwise>
    <div class="grille">
      <c:forEach var="d" items="${disponibles}">
        <article class="don-carte">
          <div class="media"><img src="${ctx}/photo/don?id=${d.id}" alt="" loading="lazy"></div>
          <div class="corps">
            <span class="titre"><c:out value="${d.titre}" /></span>
            <span class="small muted">${d.categorie.libelle}<c:if test="${not empty d.quantite}"> · <c:out value="${d.quantite}" /></c:if></span>
            <c:if test="${not empty d.description}"><span class="small"><c:out value="${d.description}" /></span></c:if>
            <details>
              <summary>Demander ce don</summary>
              <form method="post" action="${ctx}/demandes/nouvelle" style="margin-top:12px">
                <input type="hidden" name="csrf" value="${csrf}">
                <input type="hidden" name="donId" value="${d.id}">
                <div class="champ"><label for="raison${d.id}" class="obligatoire">Pourquoi en avez-vous besoin&nbsp;?</label>
                  <textarea id="raison${d.id}" name="raison" required maxlength="500"></textarea>
                  <span class="aide">Seul l'administrateur lit ce texte.</span></div>
                <div class="champ"><label for="adresse${d.id}" class="obligatoire">Adresse de livraison</label>
                  <input type="text" id="adresse${d.id}" name="adresse" required maxlength="200"></div>
                <button class="btn btn-bloc" type="submit">Envoyer ma demande</button>
              </form>
            </details>
          </div>
        </article>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>

<c:if test="${not empty recus}">
  <div class="carte" style="margin-top:24px">
    <h2><svg class="ic"><use href="#i-ok"/></svg>Dons déjà reçus</h2>
    <ul style="margin:12px 0 0;padding-left:20px">
      <c:forEach var="d" items="${recus}"><li><c:out value="${d.titre}" /> <span class="small muted">· apporté par <c:out value="${d.mission.transporteur.prenom}" /></span></li></c:forEach>
    </ul>
  </div>
</c:if>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
