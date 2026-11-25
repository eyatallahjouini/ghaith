<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Accueil" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="hero">
  <div>
    <p class="arabe" lang="ar" dir="rtl" style="font-size:1.3rem;margin:0">غيث</p>
    <h1>Donner, transporter, recevoir : la solidarité en nature, prouvée de bout en bout.</h1>
    <p class="muted">Ghaith relie les donateurs, des citoyens bénévoles qui ont un véhicule et les bénéficiaires
      suivis par nos associations partenaires. Chaque livraison est prouvée par des photos, un QR code à usage unique
      et la confirmation du bénéficiaire.</p>
    <div class="actions">
      <a class="btn" href="${ctx}/inscription">Je veux donner ou transporter</a>
      <a class="btn btn-secondaire" href="${ctx}/login">J'ai déjà un compte</a>
    </div>
  </div>
  <div class="hero-visuel" aria-hidden="true">
    <img src="${ctx}/assets/brand/ghaith-symbol.svg" alt="">
  </div>
</section>

<div class="chiffres">
  <div class="chiffre"><div class="valeur">${nbConfirmes}</div><div class="libelle">dons arrivés à destination</div></div>
  <div class="chiffre"><div class="valeur">${nbDisponibles}</div><div class="libelle">dons attendent un bénévole</div></div>
  <div class="chiffre"><div class="valeur">${nbAssociations}</div><div class="libelle">associations partenaires</div></div>
</div>

<h2>Comment ça marche</h2>
<div class="parcours">
  <div class="carte"><h3>Le donateur déclare</h3><p class="muted small">Photo, adresse de récupération et numéro de téléphone.</p></div>
  <div class="carte"><h3>L'association valide</h3><p class="muted small">L'administrateur vérifie le don et choisit l'association et le bénéficiaire.</p></div>
  <div class="carte"><h3>Un bénévole transporte</h3><p class="muted small">Il accepte la mission avec un véhicule adapté et photographie la récupération.</p></div>
  <div class="carte"><h3>Le bénéficiaire confirme</h3><p class="muted small">Il scanne le QR code à usage unique du bénévole : la livraison est prouvée.</p></div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
