<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Inscription" />
<c:set var="layout" value="auth" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="ecran-auth">
  <%@ include file="/WEB-INF/jspf/auth-visuel.jspf" %>
  <div class="auth-forme">
    <div class="boite large">
      <h1 data-reveal>Créer un compte</h1>
      <p class="intro" data-reveal style="--i:1">Un seul compte pour donner et, si vous avez un véhicule, transporter des dons.</p>
      <c:if test="${not empty erreur}">
        <div class="alerte alerte-erreur" role="alert"><svg class="ic"><use href="#i-alerte"/></svg><span><c:out value="${erreur}" /></span></div>
      </c:if>
      <form method="post" action="${ctx}/inscription" data-reveal style="--i:2">
        <input type="hidden" name="csrf" value="${csrf}">
        <div class="ligne-champs">
          <div class="champ">
            <label for="prenom" class="obligatoire">Prénom</label>
            <input type="text" id="prenom" name="prenom" required maxlength="60" autocomplete="given-name" value="<c:out value='${param.prenom}'/>">
          </div>
          <div class="champ">
            <label for="nom" class="obligatoire">Nom</label>
            <input type="text" id="nom" name="nom" required maxlength="60" autocomplete="family-name" value="<c:out value='${param.nom}'/>">
          </div>
        </div>
        <div class="champ">
          <label for="email" class="obligatoire">Email</label>
          <div class="champ-ic"><svg class="ic"><use href="#i-profil"/></svg>
            <input type="email" id="email" name="email" required maxlength="120" autocomplete="email" value="<c:out value='${param.email}'/>"></div>
        </div>
        <div class="ligne-champs">
          <div class="champ">
            <label for="telephone" class="obligatoire">Téléphone</label>
            <div class="champ-ic"><svg class="ic"><use href="#i-tel"/></svg>
              <input type="tel" id="telephone" name="telephone" required placeholder="22 123 456" autocomplete="tel" value="<c:out value='${param.telephone}'/>"></div>
          </div>
          <div class="champ">
            <label for="gouvernorat" class="obligatoire">Gouvernorat</label>
            <select id="gouvernorat" name="gouvernorat" required>
              <option value="">Choisir…</option>
              <c:forEach var="gv" items="${gouvernorats}">
                <option value="${gv}" ${param.gouvernorat == gv ? 'selected' : ''}>${gv.libelle}</option>
              </c:forEach>
            </select>
          </div>
        </div>
        <div class="ligne-champs">
          <div class="champ">
            <label for="motDePasse" class="obligatoire">Mot de passe</label>
            <div class="champ-ic"><svg class="ic"><use href="#i-cle"/></svg>
              <input type="password" id="motDePasse" name="motDePasse" required minlength="8" autocomplete="new-password">
              <button class="basculer" type="button" data-basculer="motDePasse" aria-pressed="false" aria-label="Afficher le mot de passe"><svg class="ic"><use href="#i-oeil"/></svg></button></div>
            <span class="aide">8 caractères minimum.</span>
          </div>
          <div class="champ">
            <label for="confirmation" class="obligatoire">Confirmation</label>
            <div class="champ-ic"><svg class="ic"><use href="#i-cle"/></svg>
              <input type="password" id="confirmation" name="confirmation" required minlength="8" autocomplete="new-password"></div>
          </div>
        </div>
        <button class="btn btn-bloc btn-grand anime" type="submit"><svg class="ic saut"><use href="#i-goutte"/></svg>Créer mon compte</button>
      </form>
      <p class="small muted" style="text-align:center;margin-top:20px">Déjà inscrit&nbsp;? <a href="${ctx}/login">Connexion</a></p>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
