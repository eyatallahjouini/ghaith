<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Inscription" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="carte boite-auth" style="max-width:560px">
  <h1>Créer un compte</h1>
  <p class="muted small">Un seul compte pour donner et, si vous avez un véhicule, transporter des dons.</p>
  <form method="post" action="${ctx}/inscription">
    <input type="hidden" name="csrf" value="${csrf}">
    <div class="ligne-champs">
      <div class="champ">
        <label for="prenom" class="obligatoire">Prénom</label>
        <input type="text" id="prenom" name="prenom" required maxlength="60" value="<c:out value='${param.prenom}'/>">
      </div>
      <div class="champ">
        <label for="nom" class="obligatoire">Nom</label>
        <input type="text" id="nom" name="nom" required maxlength="60" value="<c:out value='${param.nom}'/>">
      </div>
    </div>
    <div class="champ">
      <label for="email" class="obligatoire">Email</label>
      <input type="email" id="email" name="email" required maxlength="120" autocomplete="email" value="<c:out value='${param.email}'/>">
    </div>
    <div class="ligne-champs">
      <div class="champ">
        <label for="telephone" class="obligatoire">Téléphone</label>
        <input type="tel" id="telephone" name="telephone" required placeholder="22 123 456" value="<c:out value='${param.telephone}'/>">
      </div>
      <div class="champ">
        <label for="gouvernorat" class="obligatoire">Gouvernorat</label>
        <select id="gouvernorat" name="gouvernorat" required>
          <option value="">Choisir…</option>
          <c:forEach var="gv" items="${gouvernorats}">
            <option value="${gv}" ${param.gouvernorat == gv ? 'selected' : ''}>${gv.libelle}</option>
          </c:forEach>
        </select>
          <span class="aide">Bénévole : vous verrez les dons de ce gouvernorat.</span>
      </div>
    </div>
    <div class="ligne-champs">
      <div class="champ">
        <label for="motDePasse" class="obligatoire">Mot de passe</label>
        <input type="password" id="motDePasse" name="motDePasse" required minlength="8" autocomplete="new-password">
        <span class="aide">8 caractères minimum.</span>
      </div>
      <div class="champ">
        <label for="confirmation" class="obligatoire">Confirmation</label>
        <input type="password" id="confirmation" name="confirmation" required minlength="8" autocomplete="new-password">
      </div>
    </div>
    <button class="btn btn-bloc" type="submit">Créer mon compte</button>
  </form>
  <p class="small muted" style="text-align:center;margin-top:16px">Déjà inscrit ? <a href="${ctx}/login">Connexion</a></p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
