<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Mon profil" />
<c:set var="menu" value="profil" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="bienvenue">
  <div style="display:flex;gap:20px;align-items:center">
    <span class="avatar" style="width:72px;height:72px;font-size:1.5rem" aria-hidden="true"><span><c:out value="${fn:toUpperCase(fn:substring(moi.prenom,0,1))}${fn:toUpperCase(fn:substring(moi.nom,0,1))}" /></span></span>
    <div><h1 style="margin:0"><c:out value="${moi.nomComplet}" /></h1>
      <p>${moi.role.libelle} · inscrit le ${g:date(moi.dateInscription)}</p></div>
  </div>
</section>

<div class="deux-colonnes">
  <div>
    <section class="carte" data-reveal>
      <div class="carte-tete"><h2><svg class="ic"><use href="#i-profil"/></svg>Mes coordonnées</h2></div>
      <dl class="infos" style="margin-bottom:20px">
        <dt>Nom</dt><dd><c:out value="${moi.nomComplet}" /></dd>
        <dt>Email</dt><dd><c:out value="${moi.email}" /></dd>
        <dt>Profil</dt><dd>${moi.role.libelle}</dd>
      </dl>
      <form method="post" action="${ctx}/profil">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="action" value="coordonnees">
        <div class="ligne-champs">
          <div class="champ"><label for="telephone">Téléphone</label>
            <div class="champ-ic"><svg class="ic"><use href="#i-tel"/></svg><input type="tel" id="telephone" name="telephone" required value="<c:out value='${moi.telephone}'/>"></div></div>
          <div class="champ">
            <label for="gouvernorat">Gouvernorat</label>
            <select id="gouvernorat" name="gouvernorat" required>
              <option value="">Choisir…</option>
              <c:forEach var="gv" items="${gouvernorats}">
                <option value="${gv}" ${moi.gouvernorat == gv ? 'selected' : ''}>${gv.libelle}</option>
              </c:forEach>
            </select></div>
        </div>
        <button class="btn anime" type="submit"><svg class="ic saut"><use href="#i-ok"/></svg>Enregistrer</button>
      </form>
    </section>

    <c:if test="${not moi.admin}">
    <section class="carte" data-reveal>
      <div class="carte-tete"><h2><svg class="ic"><use href="#i-voiture"/></svg>Mes véhicules</h2></div>
      <p class="muted small">Déclarer un véhicule vous permet d'accepter des missions de transport dans votre gouvernorat
        (<strong>${moi.gouvernorat.libelle}</strong>). La capacité compte&nbsp;: un don de 400&nbsp;kg ne part pas dans un véhicule de 200&nbsp;kg.</p>
      <c:if test="${moi.suspendu}">
        <div class="alerte alerte-erreur"><svg class="ic"><use href="#i-alerte"/></svg><span>Votre compte transporteur est <strong>suspendu</strong>&nbsp;:
          un bénéficiaire a signalé un problème sur une de vos livraisons. L'administrateur examine le litige.</span></div>
      </c:if>
      <c:if test="${not empty vehicules}">
        <div class="table-wrap"><table>
          <tr><th>Véhicule</th><th>Immatriculation</th><th>Capacité</th><th></th></tr>
          <c:forEach var="v" items="${vehicules}">
            <tr>
              <td><strong>${v.type.libelle}</strong> <c:out value="${v.marque}" /></td>
              <td><code><c:out value="${v.immatriculation}" /></code></td>
              <td>${v.capaciteKg}&nbsp;kg</td>
              <td style="text-align:right">
                <form method="post" action="${ctx}/profil" onsubmit="return confirm('Retirer ce véhicule ?')">
                  <input type="hidden" name="csrf" value="${csrf}">
                  <input type="hidden" name="action" value="retirerVehicule">
                  <input type="hidden" name="vehiculeId" value="${v.id}">
                  <button class="btn btn-secondaire btn-petit anime" type="submit"><svg class="ic saut"><use href="#i-corbeille"/></svg>Retirer</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </table></div>
      </c:if>
      <form method="post" action="${ctx}/profil" style="margin-top:20px">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="action" value="ajouterVehicule">
        <div class="ligne-champs">
          <div class="champ"><label for="type">Type</label>
            <select id="type" name="type">
              <c:forEach var="t" items="${typesVehicule}"><option value="${t}">${t.libelle} (${t.capaciteMax} kg max)</option></c:forEach>
            </select></div>
          <div class="champ"><label for="marque">Marque / modèle</label>
            <input type="text" id="marque" name="marque" maxlength="60"></div>
          <div class="champ"><label for="immatriculation">Immatriculation</label>
            <input type="text" id="immatriculation" name="immatriculation" required maxlength="20" placeholder="215 TU 4521"
                   pattern="\s*[0-9]{1,3}\s*(TU|tu|تونس)\s*[0-9]{1,4}\s*" title="Format tunisien : 123 TU 4567"></div>
          <div class="champ"><label for="capaciteKg">Capacité (kg)</label>
            <input type="number" id="capaciteKg" name="capaciteKg" required min="1" max="20000" placeholder="300"></div>
        </div>
        <button class="btn anime" type="submit"><svg class="ic tourne"><use href="#i-plus"/></svg>Ajouter le véhicule</button>
      </form>
    </section>
    </c:if>
  </div>

  <section class="carte" data-reveal="droite">
    <div class="carte-tete"><h2><svg class="ic"><use href="#i-cle"/></svg>Mot de passe</h2></div>
    <form method="post" action="${ctx}/profil">
      <input type="hidden" name="csrf" value="${csrf}">
      <input type="hidden" name="action" value="motDePasse">
      <div class="champ"><label for="actuel">Mot de passe actuel</label>
        <input type="password" id="actuel" name="actuel" required autocomplete="current-password"></div>
      <div class="champ"><label for="nouveau">Nouveau mot de passe</label>
        <input type="password" id="nouveau" name="nouveau" required minlength="8" autocomplete="new-password"></div>
      <div class="champ"><label for="confirmationMdp">Confirmation</label>
        <input type="password" id="confirmationMdp" name="confirmation" required minlength="8" autocomplete="new-password"></div>
      <button class="btn btn-secondaire btn-bloc" type="submit">Changer le mot de passe</button>
    </form>
  </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
