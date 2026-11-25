<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Connexion" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="carte boite-auth">
  <img class="logo" src="${ctx}/assets/brand/ghaith-logo-stacked.svg" alt="Ghaith">
  <h1 style="text-align:center">Connexion</h1>
  <c:if test="${param.deconnecte != null}">
    <div class="alerte alerte-info">Vous êtes déconnecté. À bientôt !</div>
  </c:if>
  <form method="post" action="${ctx}/login">
    <input type="hidden" name="csrf" value="${csrf}">
    <input type="hidden" name="retour" value="<c:out value='${empty retour ? param.retour : retour}'/>">
    <div class="champ">
      <label for="email">Email</label>
      <input type="email" id="email" name="email" required autocomplete="username" value="<c:out value='${email}'/>" autofocus>
    </div>
    <div class="champ">
      <label for="motDePasse">Mot de passe</label>
      <input type="password" id="motDePasse" name="motDePasse" required autocomplete="current-password">
    </div>
    <button class="btn btn-bloc" type="submit">Se connecter</button>
  </form>
  <p class="small muted" style="text-align:center;margin-top:16px">
    Pas encore de compte ? <a href="${ctx}/inscription">Inscrivez-vous</a>
  </p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
