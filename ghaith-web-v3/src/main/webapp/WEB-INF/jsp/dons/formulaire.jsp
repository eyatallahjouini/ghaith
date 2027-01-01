<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="nouveau" value="${empty don.id}" />
<c:set var="pageTitle" value="${nouveau ? 'Déclarer un don' : 'Modifier le don'}" />
<c:set var="menu" value="${nouveau ? 'nouveau' : 'dons'}" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div><h1>${nouveau ? 'Déclarer un don' : 'Modifier le don'}</h1>
    <p class="sous">${nouveau ? 'Trois blocs, deux minutes. Une association le vérifie ensuite avant de chercher un bénévole.' : 'Modifiez les informations puis enregistrez.'}</p></div>
  <a class="btn btn-secondaire anime" href="${ctx}/dons${nouveau ? '' : '/detail?id='}${nouveau ? '' : don.id}"><svg class="ic glisse"><use href="#i-retour"/></svg>Annuler</a>
</div>

<form method="post" enctype="multipart/form-data" action="${ctx}/dons/${nouveau ? 'nouveau' : 'modifier'}">
  <input type="hidden" name="csrf" value="${csrf}">
  <c:if test="${not nouveau}"><input type="hidden" name="id" value="${don.id}"></c:if>

  <div class="deux-colonnes">
    <div>
      <section class="carte" data-reveal>
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-don"/></svg>Le don</h2></div>
        <div class="champ">
          <label for="titre" class="obligatoire">Que donnez-vous&nbsp;?</label>
          <input type="text" id="titre" name="titre" required maxlength="120" placeholder="Ex : Réfrigérateur en bon état" value="<c:out value='${don.titre}'/>">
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
      </section>

      <section class="carte" data-reveal>
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-lieu"/></svg>Récupération</h2></div>
        <div class="champ">
          <label for="adresseRecuperation" class="obligatoire">Adresse de récupération</label>
          <div class="champ-ic"><svg class="ic"><use href="#i-lieu"/></svg>
            <input type="text" id="adresseRecuperation" name="adresseRecuperation" required maxlength="250" value="<c:out value='${don.adresseRecuperation}'/>"></div>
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
            <div class="champ-ic"><svg class="ic"><use href="#i-tel"/></svg>
              <input type="tel" id="telephoneContact" name="telephoneContact" required value="<c:out value='${don.telephoneContact}'/>"></div>
            <span class="aide">Le bénévole vous appellera à ce numéro.</span>
          </div>
          <div class="champ">
            <label for="dateLimite">Disponible jusqu'au</label>
            <input type="date" id="dateLimite" name="dateLimite" value="${g:iso(don.dateLimite)}">
            <span class="aide">Vide = 30 jours. Ensuite le don expire.</span>
          </div>
        </div>
      </section>
    </div>

    <div>
      <c:if test="${nouveau}">
        <section class="carte" data-reveal="droite">
          <div class="carte-tete"><h2><svg class="ic"><use href="#i-photo"/></svg>Photos</h2></div>
          <p class="aide" style="margin-top:-8px">Au moins une photo (JPEG, PNG ou WEBP, 5 Mo maximum chacune).</p>
          <div class="depot anime" style="margin-bottom:12px">
            <svg class="ic ic-lg saut"><use href="#i-photo"/></svg>
            <label for="photo1" class="obligatoire">Photo principale</label>
            <span class="aide">Glissez une image ou cliquez</span><span class="nom"></span>
            <input type="file" id="photo1" name="photo1" accept="image/*" required>
          </div>
          <div class="deux-egales" style="gap:12px">
            <div class="depot anime" style="min-height:110px">
              <svg class="ic saut"><use href="#i-plus"/></svg><label for="photo2">Photo 2</label><span class="nom"></span>
              <input type="file" id="photo2" name="photo2" accept="image/*">
            </div>
            <div class="depot anime" style="min-height:110px">
              <svg class="ic saut"><use href="#i-plus"/></svg><label for="photo3">Photo 3</label><span class="nom"></span>
              <input type="file" id="photo3" name="photo3" accept="image/*">
            </div>
          </div>
        </section>
      </c:if>
      <section class="carte accent" data-reveal="droite">
        <h2 style="display:flex;gap:8px;align-items:center"><svg class="ic"><use href="#i-info"/></svg>Et ensuite&nbsp;?</h2>
        <ul class="journal" style="margin-top:12px">
          <li>L'administrateur vérifie le don et choisit une association.</li>
          <li>Un bénévole avec un véhicule adapté accepte la mission.</li>
          <li>Vous suivez chaque étape, photos à l'appui.</li>
        </ul>
        <button class="btn btn-bloc btn-grand anime" type="submit" style="margin-top:8px"><svg class="ic saut"><use href="#i-ok"/></svg>${nouveau ? 'Envoyer mon don' : 'Enregistrer'}</button>
      </section>
    </div>
  </div>
</form>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
