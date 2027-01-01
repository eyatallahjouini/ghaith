<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mission" />
<c:set var="menu" value="missions" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="s" value="${don.statut.name()}" />
<c:set var="enCours" value="${mission.statut.name() == 'EN_COURS'}" />
<c:set var="monTour" value="${enCours and mission.transporteur.id == moi.id}" />

<div class="entete-page">
  <div>
    <p class="small muted" style="margin:0">Mission n°${mission.id} · ${mission.statut.libelle} · <c:out value="${mission.vehicule.libelle}" /></p>
    <h1><c:out value="${don.titre}" /> <span class="badge badge-${don.statut.couleur}">${don.statut.libelle}</span></h1>
  </div>
  <a class="btn btn-secondaire btn-petit" href="${ctx}/dons/detail?id=${don.id}">Voir la fiche du don</a>
</div>

<div class="deux-colonnes">
  <div>
    <div class="carte">
      <h2>1. Récupérer chez le donateur</h2>
      <dl class="infos">
        <dt>Donateur</dt><dd><c:out value="${don.donateur.nomComplet}" /></dd>
        <dt>Téléphone</dt><dd><a href="tel:${fn:escapeXml(don.telephoneContact)}"><c:out value="${don.telephoneContact}" /></a></dd>
        <dt>Adresse</dt><dd><c:out value="${don.adresseRecuperation}" />, <c:out value="${don.gouvernorat.libelle}" /></dd>
        <dt>Quantité</dt><dd><c:out value="${don.quantite}" /> · ${don.poidsKg} kg</dd>
      </dl>
      <c:if test="${monTour and s == 'AFFECTE'}">
        <form method="post" enctype="multipart/form-data" action="${ctx}/missions/recuperation" style="margin-top:16px">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${mission.id}">
          <div class="champ">
            <label for="photoRecup" class="obligatoire">Photo du don au moment de la récupération</label>
            <input type="file" id="photoRecup" name="photo" accept="image/*" capture="environment" required>
          </div>
          <button class="btn btn-bloc" type="submit">J'ai récupéré le don</button>
        </form>
      </c:if>
      <c:if test="${not empty mission.dateRecuperation}"><p class="small muted" style="margin-top:10px">✓ Récupéré le ${g:date(mission.dateRecuperation)}</p></c:if>
    </div>

    <div class="carte">
      <h2>2. Livrer au bénéficiaire</h2>
      <dl class="infos">
        <dt>Association</dt><dd><c:out value="${don.association.nom}" /> · <c:out value="${don.association.telephone}" /></dd>
        <c:choose>
          <c:when test="${not empty don.beneficiaire}">
            <dt>Bénéficiaire</dt><dd><c:out value="${don.beneficiaire.nom}" /></dd>
            <dt>Adresse</dt><dd><c:out value="${don.beneficiaire.adresse}" />, <c:out value="${don.beneficiaire.ville}" /></dd>
            <dt>Téléphone</dt><dd><c:out value="${don.beneficiaire.telephone}" /></dd>
          </c:when>
          <c:otherwise>
            <dt>Adresse</dt><dd><c:out value="${don.association.adresse}" /> (à l'association)</dd>
          </c:otherwise>
        </c:choose>
      </dl>
      <c:if test="${monTour and s == 'RECUPERE'}">
        <form method="post" enctype="multipart/form-data" action="${ctx}/missions/livraison" style="margin-top:16px">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${mission.id}">
          <div class="champ">
            <label for="photoLivr" class="obligatoire">Photo de la livraison</label>
            <input type="file" id="photoLivr" name="photo" accept="image/*" capture="environment" required>
          </div>
          <button class="btn btn-bloc" type="submit">J'ai livré le don</button>
        </form>
      </c:if>
      <c:if test="${not empty mission.dateLivraison}"><p class="small muted" style="margin-top:10px">✓ Livré le ${g:date(mission.dateLivraison)}</p></c:if>
    </div>

    <c:if test="${monTour and s == 'AFFECTE'}">
      <div class="carte">
        <h2>Un empêchement ?</h2>
        <form method="post" action="${ctx}/missions/abandonner" onsubmit="return confirm('Abandonner cette mission ? Le don sera proposé à d\'autres bénévoles.')">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${mission.id}">
          <div class="champ"><label for="raison">Raison (facultatif)</label>
            <input type="text" id="raison" name="raison" maxlength="200"></div>
          <button class="btn btn-danger" type="submit">Abandonner la mission</button>
        </form>
      </div>
    </c:if>
  </div>

  <div>
    <div class="carte">
      <h2>3. Code du bénéficiaire</h2>
      <c:choose>
        <c:when test="${empty mission.qrToken}">
          <p class="muted">Le bénéficiaire reçoit son code après la récupération du don.</p>
        </c:when>
        <c:when test="${mission.qrUtilise}">
          <p class="muted">Le bénéficiaire a répondu.</p>
        </c:when>
        <c:when test="${mission.codeBloque and not moi.admin}">
          <p class="muted">Trop de codes faux&nbsp;: le code est bloqué. L'administrateur est prévenu et va en générer un nouveau.</p>
        </c:when>
        <c:when test="${not mission.qrValide or mission.codeBloque}">
          <p class="muted">${mission.codeBloque ? 'Le code est bloqué après trop de codes faux.' : 'Le code du bénéficiaire a expiré.'}</p>
          <c:if test="${monTour or moi.admin}">
            <form method="post" action="${ctx}/missions/nouveau-qr">
              <input type="hidden" name="csrf" value="${csrf}">
              <input type="hidden" name="id" value="${mission.id}">
              <button class="btn btn-bloc" type="submit">Envoyer un nouveau code au bénéficiaire</button>
            </form>
          </c:if>
        </c:when>
        <c:when test="${moi.admin}">
          <p class="muted">Code à donner au bénéficiaire s'il n'a pas accès à sa page&nbsp;:</p>
          <p class="code-court" style="font-size:2rem;font-weight:700;letter-spacing:.3em;margin:0;text-align:center"><c:out value="${mission.codeCourt}" /></p>
        </c:when>
        <c:when test="${monTour and s == 'LIVRE'}">
          <p class="muted">Demandez son code au bénéficiaire&nbsp;: il le voit sur sa page. Vous pouvez aussi scanner son QR code avec votre téléphone.</p>
          <form method="post" action="${ctx}/missions/code">
            <input type="hidden" name="csrf" value="${csrf}">
            <input type="hidden" name="id" value="${mission.id}">
            <div class="champ"><label for="code" class="obligatoire">Code à 6 chiffres</label>
              <input type="text" id="code" name="code" required inputmode="numeric" pattern="[0-9 ]{6,7}" maxlength="7" placeholder="123456" autocomplete="off"></div>
            <button class="btn btn-bloc" type="submit">Confirmer la livraison</button>
          </form>
        </c:when>
        <c:otherwise>
          <p class="muted">Enregistrez d'abord la livraison avec une photo, puis demandez son code au bénéficiaire.</p>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="carte">
      <h2>Preuves photo</h2>
      <div class="galerie">
        <c:forEach var="p" items="${don.photos}">
          <figure><img src="${ctx}/photo?id=${p.id}" alt="${p.type.libelle}" loading="lazy"><figcaption>${p.type.libelle}</figcaption></figure>
        </c:forEach>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
