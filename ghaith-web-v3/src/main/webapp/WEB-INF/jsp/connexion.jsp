<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Connexion" />
<c:set var="layout" value="auth" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="ecran-auth">
  <%@ include file="/WEB-INF/jspf/auth-visuel.jspf" %>
  <div class="auth-forme">
    <div class="boite">
      <h1 data-reveal>Bon retour&nbsp;👋</h1>
      <p class="intro" data-reveal style="--i:1">Connectez-vous pour suivre vos dons et vos missions.</p>

      <c:if test="${param.deconnecte != null}">
        <div class="alerte alerte-info" role="status"><svg class="ic"><use href="#i-info"/></svg><span>Vous êtes déconnecté. À bientôt&nbsp;!</span></div>
      </c:if>
      <c:if test="${not empty erreur}">
        <div class="alerte alerte-erreur" role="alert"><svg class="ic"><use href="#i-alerte"/></svg><span><c:out value="${erreur}" /></span></div>
      </c:if>

      <form method="post" action="${ctx}/login" data-reveal style="--i:2">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="retour" value="<c:out value='${empty retour ? param.retour : retour}'/>">
        <div class="champ">
          <label for="email">Email</label>
          <div class="champ-ic"><svg class="ic"><use href="#i-profil"/></svg>
            <input type="email" id="email" name="email" required autocomplete="username" value="<c:out value='${email}'/>" placeholder="vous@exemple.tn" autofocus></div>
        </div>
        <div class="champ">
          <label for="motDePasse">Mot de passe</label>
          <div class="champ-ic"><svg class="ic"><use href="#i-cle"/></svg>
            <input type="password" id="motDePasse" name="motDePasse" required autocomplete="current-password" placeholder="••••••••">
            <button class="basculer" type="button" data-basculer="motDePasse" aria-pressed="false" aria-label="Afficher le mot de passe"><svg class="ic"><use href="#i-oeil"/></svg></button></div>
        </div>
        <button class="btn btn-bloc btn-grand anime" type="submit">Se connecter<svg class="ic glisse-auto"><use href="#i-fleche"/></svg></button>
      </form>
      <p class="small muted" style="text-align:center;margin-top:20px">Pas encore de compte&nbsp;? <a href="${ctx}/inscription">Inscrivez-vous</a></p>

      <div class="comptes-demo" data-reveal style="--i:3">
        <strong>Comptes de démonstration</strong> (cliquer pour remplir)<br>
        <button type="button" data-demo-email="admin@ghaith.tn" data-demo-mdp="Admin@2026">Admin</button>
        <button type="button" data-demo-email="sarra@ghaith.tn" data-demo-mdp="Ghaith@2026">Sarra · donatrice</button>
        <button type="button" data-demo-email="youssef@ghaith.tn" data-demo-mdp="Ghaith@2026">Youssef · bénévole</button>
        <button type="button" data-demo-email="amira@ghaith.tn" data-demo-mdp="Ghaith@2026">Amira · les deux</button>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
