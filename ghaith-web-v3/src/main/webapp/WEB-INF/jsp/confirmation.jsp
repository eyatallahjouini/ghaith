<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Confirmer la réception" />
<c:set var="layout" value="centre" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="s" value="${don.statut.name()}" />

<div class="boite-centre">
  <img class="symbole" src="${ctx}/assets/brand/ghaith-symbol.svg" alt="" width="57" height="76">
  <h1>Avez-vous bien reçu ce don&nbsp;?</h1>

  <dl class="infos">
    <dt><svg class="ic"><use href="#i-don"/></svg>Don</dt><dd><strong><c:out value="${don.titre}" /></strong> (<c:out value="${don.quantite}" />)</dd>
    <dt><svg class="ic"><use href="#i-camion"/></svg>Apporté par</dt><dd><c:out value="${mission.transporteur.prenom}" /></dd>
    <dt><svg class="ic"><use href="#i-association"/></svg>Association</dt><dd><c:out value="${don.association.nom}" /></dd>
    <c:if test="${not empty don.beneficiaire}"><dt><svg class="ic"><use href="#i-beneficiaire"/></svg>Pour</dt><dd><c:out value="${don.beneficiaire.nom}" /></dd></c:if>
  </dl>

  <c:choose>
    <c:when test="${mission.qrUtilise}">
      <div class="alerte alerte-info" style="text-align:left"><svg class="ic"><use href="#i-info"/></svg><span>Ce QR code a déjà été utilisé. Statut du don&nbsp;: <strong>${don.statut.libelle}</strong>.</span></div>
    </c:when>
    <c:when test="${not mission.qrValide}">
      <div class="alerte alerte-erreur" style="text-align:left"><svg class="ic"><use href="#i-horloge"/></svg><span>Ce QR code a expiré. Demandez au bénévole d'en générer un nouveau.</span></div>
    </c:when>
    <c:when test="${s == 'RECUPERE'}">
      <div class="alerte alerte-info" style="text-align:left"><svg class="ic"><use href="#i-photo"/></svg><span>Le bénévole doit d'abord enregistrer la livraison (photo) sur son téléphone, puis rechargez cette page.</span></div>
    </c:when>
    <c:when test="${s == 'LIVRE'}">
      <form method="post" action="${ctx}/confirmation" style="text-align:left">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="code" value="<c:out value='${code}'/>">
        <div class="champ">
          <label for="commentaire">Un mot pour le donateur ou un problème à signaler</label>
          <textarea id="commentaire" name="commentaire" maxlength="500" placeholder="Facultatif si tout va bien, obligatoire en cas de problème"></textarea>
        </div>
        <div class="actions">
          <button class="btn btn-grand anime" type="submit" name="reponse" value="recu" style="flex:1"><svg class="ic saut"><use href="#i-ok"/></svg>Oui, je l'ai bien reçu</button>
          <button class="btn btn-danger btn-grand" type="submit" name="reponse" value="probleme">Signaler un problème</button>
        </div>
      </form>
    </c:when>
    <c:otherwise>
      <div class="alerte alerte-info" style="text-align:left"><svg class="ic"><use href="#i-info"/></svg><span>Statut du don&nbsp;: <strong>${don.statut.libelle}</strong>.</span></div>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
