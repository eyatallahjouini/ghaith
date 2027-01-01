<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="nouveau" value="${empty don.id}" />
<c:set var="pageTitle" value="${nouveau ? 'Déclarer un don' : 'Modifier le don'}" />
<c:set var="menu" value="dons" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>${nouveau ? 'Déclarer un don' : 'Modifier le don'}</h1>

<form class="carte" method="post" enctype="multipart/form-data"
      action="${ctx}/dons/${nouveau ? 'nouveau' : 'modifier'}">
  <input type="hidden" name="csrf" value="${csrf}">
  <c:if test="${not nouveau}"><input type="hidden" name="id" value="${don.id}"></c:if>

  <div class="champ">
    <label for="titre" class="obligatoire">Que donnez-vous ?</label>
    <input type="text" id="titre" name="titre" required maxlength="120" placeholder="Ex : Réfrigérateur en bon état"
           value="<c:out value='${don.titre}'/>">
  </div>
  <div class="ligne-champs">
    <div class="champ">
      <label for="categorie" class="obligatoire">Catégorie</label>
      <select id="categorie" name="categorie" required>
        <option value="">Choisir…</option>
        <c:forEach var="cat" items="${categories}">
          <option value="${cat}" ${don.categorie == cat ? 'selected' : ''}>${cat.libelle}</option>
        </c:forEach>
      </select>
    </div>
    <div class="champ">
      <label for="quantite">Quantité</label>
      <input type="text" id="quantite" name="quantite" maxlength="60" placeholder="Ex : 3 sacs" value="<c:out value='${don.quantite}'/>">
    </div>
    <div class="champ">
      <label for="poidsKg" class="obligatoire">Poids estimé (kg)</label>
      <input type="number" id="poidsKg" name="poidsKg" required min="1" max="5000" step="1" placeholder="Ex : 25" value="${don.poidsKg}">
      <span class="aide">Seul un véhicule assez grand pourra le transporter.</span>
    </div>
  </div>
  <div class="champ">
    <label for="description">Description</label>
    <textarea id="description" name="description" maxlength="1000" placeholder="État, dimensions, précisions utiles…"><c:out value="${don.description}" /></textarea>
  </div>

  <h2 style="margin-top:8px">Récupération</h2>
  <div class="champ">
    <label for="adresseRecuperation" class="obligatoire">Adresse de récupération</label>
    <input type="text" id="adresseRecuperation" name="adresseRecuperation" required maxlength="250"
           value="<c:out value='${don.adresseRecuperation}'/>">
  </div>
  <div class="ligne-champs">
    <div class="champ">
      <label for="gouvernorat" class="obligatoire">Gouvernorat</label>
      <select id="gouvernorat" name="gouvernorat" required>
        <option value="">Choisir…</option>
        <c:forEach var="gv" items="${gouvernorats}">
          <option value="${gv}" ${don.gouvernorat == gv ? 'selected' : ''}>${gv.libelle}</option>
        </c:forEach>
      </select>
      <span class="aide">Seuls les bénévoles de ce gouvernorat pourront le transporter.</span>
    </div>
    <div class="champ">
      <label for="telephoneContact" class="obligatoire">Téléphone</label>
      <input type="tel" id="telephoneContact" name="telephoneContact" required value="<c:out value='${don.telephoneContact}'/>">
      <span class="aide">Le bénévole vous appellera à ce numéro.</span>
    </div>
    <div class="champ">
      <label for="dateLimite">Disponible jusqu'au</label>
      <input type="date" id="dateLimite" name="dateLimite" value="${g:iso(don.dateLimite)}">
      <span class="aide">Vide = 30 jours. Ensuite le don expire.</span>
    </div>
  </div>

  <c:if test="${nouveau}">
    <h2 style="margin-top:8px">Photos</h2>
    <p class="aide">Au moins une photo (JPEG, PNG ou WEBP, 5 Mo maximum chacune).</p>
    <div class="ligne-champs">
      <div class="champ"><label for="photo1" class="obligatoire">Photo 1</label>
        <input type="file" id="photo1" name="photo1" accept="image/*" required></div>
      <div class="champ"><label for="photo2">Photo 2</label>
        <input type="file" id="photo2" name="photo2" accept="image/*"></div>
      <div class="champ"><label for="photo3">Photo 3</label>
        <input type="file" id="photo3" name="photo3" accept="image/*"></div>
    </div>
  </c:if>

  <div class="actions" style="margin-top:8px">
    <button class="btn" type="submit">${nouveau ? 'Envoyer mon don' : 'Enregistrer'}</button>
    <a class="btn btn-secondaire" href="${ctx}/dons${nouveau ? '' : '/detail?id='}${nouveau ? '' : don.id}">Annuler</a>
  </div>
</form>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
