<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mon profil" />
<c:set var="menu" value="profil" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<h1>Mon profil</h1>

<div class="deux-colonnes">
  <div>
    <div class="carte">
      <h2>Mes coordonnées</h2>
      <dl class="infos" style="margin-bottom:16px">
        <dt>Nom</dt><dd><c:out value="${moi.nomComplet}" /></dd>
        <dt>Email</dt><dd><c:out value="${moi.email}" /></dd>
        <dt>Profil</dt><dd>${moi.role.libelle}</dd>
        <dt>Inscrit le</dt><dd>${g:date(moi.dateInscription)}</dd>
      </dl>
      <form method="post" action="${ctx}/profil">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="action" value="coordonnees">
        <div class="ligne-champs">
          <div class="champ"><label for="telephone">Téléphone</label>
            <input type="tel" id="telephone" name="telephone" required value="<c:out value='${moi.telephone}'/>"></div>
          <div class="champ"><label for="ville">Ville</label>
            <input type="text" id="ville" name="ville" required value="<c:out value='${moi.ville}'/>"></div>
        </div>
        <button class="btn" type="submit">Enregistrer</button>
      </form>
    </div>

    <c:if test="${not moi.admin}">
    <div class="carte">
      <h2>Mes véhicules</h2>
      <p class="muted small">Déclarer un véhicule vous permet d'accepter des missions de transport.
        Le type compte : une moto ne peut pas transporter une armoire.</p>
      <c:if test="${not empty vehicules}">
        <div class="table-wrap"><table>
          <tr><th>Véhicule</th><th>Immatriculation</th><th></th></tr>
          <c:forEach var="v" items="${vehicules}">
            <tr>
              <td>${v.type.libelle} <c:out value="${v.marque}" /></td>
              <td><c:out value="${v.immatriculation}" /></td>
              <td style="text-align:right">
                <form method="post" action="${ctx}/profil" onsubmit="return confirm('Retirer ce véhicule ?')">
                  <input type="hidden" name="csrf" value="${csrf}">
                  <input type="hidden" name="action" value="retirerVehicule">
                  <input type="hidden" name="vehiculeId" value="${v.id}">
                  <button class="btn btn-secondaire btn-petit" type="submit">Retirer</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </table></div>
      </c:if>
      <form method="post" action="${ctx}/profil" style="margin-top:16px">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="action" value="ajouterVehicule">
        <div class="ligne-champs">
          <div class="champ"><label for="type">Type</label>
            <select id="type" name="type">
              <c:forEach var="t" items="${typesVehicule}"><option value="${t}">${t.libelle}</option></c:forEach>
            </select></div>
          <div class="champ"><label for="marque">Marque / modèle</label>
            <input type="text" id="marque" name="marque" maxlength="60"></div>
          <div class="champ"><label for="immatriculation">Immatriculation</label>
            <input type="text" id="immatriculation" name="immatriculation" required maxlength="20" placeholder="215 TU 4521"></div>
        </div>
        <button class="btn" type="submit">Ajouter le véhicule</button>
      </form>
    </div>
    </c:if>
  </div>

  <div class="carte">
    <h2>Mot de passe</h2>
    <form method="post" action="${ctx}/profil">
      <input type="hidden" name="csrf" value="${csrf}">
      <input type="hidden" name="action" value="motDePasse">
      <div class="champ"><label for="actuel">Mot de passe actuel</label>
        <input type="password" id="actuel" name="actuel" required autocomplete="current-password"></div>
      <div class="champ"><label for="nouveau">Nouveau mot de passe</label>
        <input type="password" id="nouveau" name="nouveau" required minlength="8" autocomplete="new-password"></div>
      <div class="champ"><label for="confirmationMdp">Confirmation</label>
        <input type="password" id="confirmationMdp" name="confirmation" required minlength="8" autocomplete="new-password"></div>
      <button class="btn btn-secondaire" type="submit">Changer le mot de passe</button>
    </form>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
