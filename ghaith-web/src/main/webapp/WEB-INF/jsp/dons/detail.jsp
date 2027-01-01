<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="${don.titre}" />
<c:set var="menu" value="dons" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="s" value="${don.statut.name()}" />
<c:choose>
  <c:when test="${s == 'CONFIRME'}"><c:set var="rang" value="6" /></c:when>
  <c:when test="${s == 'LIVRE' or s == 'LITIGE'}"><c:set var="rang" value="5" /></c:when>
  <c:when test="${s == 'RECUPERE'}"><c:set var="rang" value="4" /></c:when>
  <c:when test="${s == 'AFFECTE'}"><c:set var="rang" value="3" /></c:when>
  <c:when test="${s == 'VALIDE'}"><c:set var="rang" value="2" /></c:when>
  <c:otherwise><c:set var="rang" value="1" /></c:otherwise>
</c:choose>

<div class="entete-page">
  <div>
    <p class="small muted" style="margin:0">Don n°${don.id} · ${don.categorie.libelle} · déclaré le ${g:date(don.dateCreation)}</p>
    <h1><c:out value="${don.titre}" /> <span class="badge badge-${don.statut.couleur}">${don.statut.libelle}</span></h1>
  </div>
  <div class="actions">
    <c:if test="${(estDonateur and s == 'PROPOSE') or moi.admin}">
      <c:if test="${s == 'PROPOSE' or moi.admin}">
        <a class="btn btn-secondaire btn-petit" href="${ctx}/dons/modifier?id=${don.id}">Modifier</a>
      </c:if>
      <form method="post" action="${ctx}/dons/supprimer" onsubmit="return confirm('Supprimer définitivement ce don ?')">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="id" value="${don.id}">
        <button class="btn btn-danger btn-petit" type="submit">Supprimer</button>
      </form>
    </c:if>
  </div>
</div>

<ol class="etapes" aria-label="Avancement du don">
  <li class="${rang > 1 ? 'fait' : (rang == 1 ? 'courant' : '')}">Proposé</li>
  <li class="${rang > 2 ? 'fait' : (rang == 2 ? 'courant' : '')}">Validé</li>
  <li class="${rang > 3 ? 'fait' : (rang == 3 ? 'courant' : '')}">Affecté</li>
  <li class="${rang > 4 ? 'fait' : (rang == 4 ? 'courant' : '')}">Récupéré</li>
  <li class="${rang > 5 ? 'fait' : (rang == 5 ? 'courant' : '')}">Livré</li>
  <li class="${rang == 6 ? 'fait' : ''}">Confirmé</li>
</ol>
<div style="height:18px"></div>

<c:if test="${s == 'REFUSE'}">
  <div class="alerte alerte-erreur"><strong>Don refusé :</strong> <c:out value="${don.motifRefus}" /></div>
</c:if>
<c:if test="${s == 'EXPIRE'}">
  <div class="alerte alerte-info">Ce don a expiré le ${g:date(don.dateLimite)} : aucun bénévole n'a pu s'en charger à temps.</div>
</c:if>
<c:if test="${s == 'LITIGE'}">
  <div class="alerte alerte-erreur"><strong>Litige en cours.</strong> Le bénéficiaire a signalé un problème. L'administrateur examine la situation.</div>
</c:if>

<div class="deux-colonnes">
  <div>
    <div class="carte">
      <div class="galerie">
        <c:forEach var="p" items="${don.photos}">
          <figure>
            <a href="${ctx}/photo?id=${p.id}" target="_blank" rel="noopener"><img src="${ctx}/photo?id=${p.id}" alt="${p.type.libelle}" loading="lazy"></a>
            <figcaption>${p.type.libelle} · ${g:date(p.dateAjout)}</figcaption>
          </figure>
        </c:forEach>
      </div>
      <c:if test="${not empty don.description}">
        <p style="margin-top:16px;white-space:pre-line"><c:out value="${don.description}" /></p>
      </c:if>
    </div>

    <div class="carte">
      <h2>Informations</h2>
      <dl class="infos">
        <dt>Quantité</dt><dd><c:out value="${empty don.quantite ? '-' : don.quantite}" /></dd>
        <dt>Poids</dt><dd>${don.poidsKg} kg</dd>
        <dt>Adresse</dt><dd><c:out value="${don.adresseRecuperation}" /> (gouvernorat de ${don.gouvernorat.libelle})</dd>
        <c:if test="${not empty don.beneficiaire}"><dt>Livraison à</dt><dd><c:out value="${don.beneficiaire.ville}" /></dd></c:if>
        <dt>Téléphone</dt><dd><a href="tel:${fn:escapeXml(don.telephoneContact)}"><c:out value="${don.telephoneContact}" /></a></dd>
        <dt>Donateur</dt><dd><c:out value="${don.donateur.nomComplet}" /></dd>
        <dt>Disponible jusqu'au</dt><dd>${g:date(don.dateLimite)}</dd>
        <c:if test="${not empty don.association}">
          <dt>Association</dt><dd><c:out value="${don.association.nom}" /> (<c:out value="${don.association.ville}" />)</dd>
        </c:if>
        <c:if test="${not empty don.beneficiaire and (moi.admin or estTransporteur)}">
          <dt>Bénéficiaire</dt><dd><c:out value="${don.beneficiaire.nom}" /> · <c:out value="${don.beneficiaire.adresse}" />, <c:out value="${don.beneficiaire.ville}" /></dd>
        </c:if>
      </dl>
    </div>

    <div class="carte">
      <h2>Historique</h2>
      <ul class="journal">
        <c:forEach var="h" items="${don.historique}">
          <li>
            <span class="badge badge-${h.nouveauStatut.couleur}">${h.nouveauStatut.libelle}</span>
            <strong><c:out value="${h.acteur}" /></strong>
            <c:if test="${not empty h.commentaire}"> — <c:out value="${h.commentaire}" /></c:if>
            <div class="quand">${g:date(h.date)}</div>
          </li>
        </c:forEach>
      </ul>
    </div>
  </div>

  <div>
    <%-- ===== Administrateur : validation / refus ===== --%>
    <c:if test="${moi.admin and s == 'PROPOSE'}">
      <div class="carte">
        <h2>Valider le don</h2>
        <form method="post" action="${ctx}/admin/dons/valider">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${don.id}">
          <div class="champ">
            <label for="associationId" class="obligatoire">Association partenaire</label>
            <select id="associationId" name="associationId" required>
              <option value="">Choisir…</option>
              <c:forEach var="a" items="${associations}">
                <option value="${a.id}" ${a.ville == don.gouvernorat.libelle ? 'selected' : ''}><c:out value="${a.nom}" /> — <c:out value="${a.ville}" /></option>
              </c:forEach>
            </select>
          </div>
          <div class="champ">
            <label for="beneficiaireId">Qui reçoit le don&nbsp;?</label>
            <select id="beneficiaireId" name="beneficiaireId">
              <option value="">Personne encore : les familles pourront le demander</option>
              <option value="association">L'association elle-même</option>
              <c:forEach var="b" items="${beneficiaires}">
                <c:if test="${b.nom != b.association.nom}"><option value="${b.id}"><c:out value="${b.nom}" /> (<c:out value="${b.association.nom}" />)</option></c:if>
              </c:forEach>
            </select>
            <span class="aide">Une famille de la liste doit être suivie par l'association choisie.</span>
          </div>
          <button class="btn btn-bloc" type="submit">Valider</button>
        </form>
      </div>
      <div class="carte">
        <h2>Refuser</h2>
        <form method="post" action="${ctx}/admin/dons/refuser">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${don.id}">
          <div class="champ">
            <label for="motif" class="obligatoire">Motif (envoyé au donateur)</label>
            <textarea id="motif" name="motif" required maxlength="500"></textarea>
          </div>
          <button class="btn btn-danger btn-bloc" type="submit">Refuser le don</button>
        </form>
      </div>
    </c:if>

    <%-- ===== Administrateur : demandes recues, ou attribution a une famille sans compte ===== --%>
    <c:if test="${moi.admin and don.ouvertAuxDemandes}">
      <div class="carte">
        <h2>Demandes reçues</h2>
        <p class="small muted">Vérifiez avec <strong><c:out value="${don.association.nom}" /></strong> (<c:out value="${don.association.telephone}" />) avant d'accepter.</p>
        <c:set var="nbAttente" value="0" />
        <c:forEach var="x" items="${demandes}">
          <c:if test="${x.statut.name() == 'EN_ATTENTE'}">
            <c:set var="nbAttente" value="${nbAttente + 1}" />
            <div style="border-top:1px solid var(--line, #dde5e7);padding:16px 0">
              <strong><c:out value="${x.demandeur.nomComplet}" /></strong> <span class="small muted">· <c:out value="${x.demandeur.telephone}" /> · ${g:date(x.dateCreation)}</span>
              <p style="margin:8px 0"><c:out value="${x.raison}" /></p>
              <p class="small muted">Adresse&nbsp;: <c:out value="${x.adresse}" />, <strong>${x.demandeur.gouvernorat.libelle}</strong></p>
              <form method="post" action="${ctx}/admin/demandes/accepter" style="margin-bottom:8px">
                <input type="hidden" name="csrf" value="${csrf}">
                <input type="hidden" name="id" value="${x.id}">
                <button class="btn btn-bloc" type="submit">Accepter cette demande</button>
              </form>
              <details>
                <summary class="small">Refuser</summary>
                <form method="post" action="${ctx}/admin/demandes/refuser" style="margin-top:8px">
                  <input type="hidden" name="csrf" value="${csrf}">
                  <input type="hidden" name="id" value="${x.id}">
                  <div class="champ"><label for="motif${x.id}" class="obligatoire">Motif (envoyé à la personne)</label>
                    <textarea id="motif${x.id}" name="motif" required maxlength="500"></textarea></div>
                  <button class="btn btn-danger btn-bloc" type="submit">Refuser la demande</button>
                </form>
              </details>
            </div>
          </c:if>
        </c:forEach>
        <c:if test="${nbAttente == 0}"><p class="muted">Aucune demande pour l'instant.</p></c:if>
        <details>
          <summary class="small">Attribuer à l'association ou à une famille sans compte</summary>
          <form method="post" action="${ctx}/admin/dons/attribuer" style="margin-top:8px">
            <input type="hidden" name="csrf" value="${csrf}">
            <input type="hidden" name="id" value="${don.id}">
            <div class="champ"><label for="attribuerA" class="obligatoire">Qui reçoit le don&nbsp;?</label>
              <select id="attribuerA" name="beneficiaireId" required>
                <option value="">Choisir…</option>
                <option value="association">L'association elle-même</option>
                <c:forEach var="b" items="${beneficiaires}"><c:if test="${b.association.id == don.association.id and b.nom != b.association.nom}"><option value="${b.id}"><c:out value="${b.nom}" /></option></c:if></c:forEach>
              </select></div>
            <button class="btn btn-secondaire btn-bloc" type="submit">Attribuer</button>
          </form>
        </details>
      </div>
    </c:if>

    <c:if test="${moi.admin and s == 'LITIGE'}">
      <div class="carte">
        <h2>Clore le litige</h2>
        <form method="post" action="${ctx}/admin/dons/litige">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${don.id}">
          <div class="champ">
            <label for="decision" class="obligatoire">Décision</label>
            <textarea id="decision" name="decision" required maxlength="500" placeholder="Ex : appel du bénéficiaire, la roue a été réparée par l'association."></textarea>
          </div>
          <button class="btn btn-bloc" type="submit">Clore et confirmer le don</button>
        </form>
      </div>
    </c:if>

    <%-- ===== Benevole : accepter la mission ===== --%>
    <c:if test="${don.pretATransporter and not estDonateur and not moi.admin}">
      <div class="carte">
        <h2>Transporter ce don</h2>
        <c:choose>
          <c:when test="${moi.suspendu}">
            <p class="muted">Votre compte transporteur est suspendu le temps que l'administrateur examine un litige.</p>
          </c:when>
          <c:when test="${not aDesVehicules}">
            <p class="muted">Pour transporter un don, <a href="${ctx}/profil">ajoutez d'abord un véhicule</a> à votre profil.</p>
          </c:when>
          <c:when test="${empty vehiculesCompatibles}">
            <p class="muted">Ce don pèse <strong>${don.poidsKg} kg</strong> : aucun de vos véhicules n'a une capacité suffisante.</p>
          </c:when>
          <c:otherwise>
            <form method="post" action="${ctx}/missions/accepter">
              <input type="hidden" name="csrf" value="${csrf}">
              <input type="hidden" name="donId" value="${don.id}">
              <div class="champ">
                <label for="vehiculeId">Avec quel véhicule ?</label>
                <select id="vehiculeId" name="vehiculeId">
                  <c:forEach var="v" items="${vehiculesCompatibles}"><option value="${v.id}"><c:out value="${v.libelle}" /></option></c:forEach>
                </select>
              </div>
              <button class="btn btn-accent btn-bloc" type="submit">J'accepte la mission</button>
            </form>
          </c:otherwise>
        </c:choose>
      </div>
    </c:if>

    <%-- ===== Mission ===== --%>
    <c:if test="${not empty mission}">
      <div class="carte">
        <h2>Transport</h2>
        <dl class="infos">
          <dt>Bénévole</dt><dd><c:out value="${mission.transporteur.nomComplet}" /></dd>
          <dt>Téléphone</dt><dd><c:out value="${mission.transporteur.telephone}" /></dd>
          <dt>Véhicule</dt><dd><c:out value="${mission.vehicule.libelle}" /></dd>
          <dt>Acceptée le</dt><dd>${g:date(mission.dateAcceptation)}</dd>
          <c:if test="${not empty mission.dateRecuperation}"><dt>Récupéré le</dt><dd>${g:date(mission.dateRecuperation)}</dd></c:if>
          <c:if test="${not empty mission.dateLivraison}"><dt>Livré le</dt><dd>${g:date(mission.dateLivraison)}</dd></c:if>
          <c:if test="${not empty mission.dateConfirmation}"><dt>Confirmé le</dt><dd>${g:date(mission.dateConfirmation)}</dd></c:if>
        </dl>
        <c:if test="${estTransporteur or moi.admin}">
          <p style="margin-top:14px"><a class="btn btn-secondaire btn-bloc" href="${ctx}/missions/detail?id=${mission.id}">Ouvrir la mission</a></p>
        </c:if>
      </div>
    </c:if>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
