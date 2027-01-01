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
    <p class="meta"><span>Don n°${don.id}</span>·<span>${don.categorie.libelle}</span>·<span>déclaré le ${g:date(don.dateCreation)}</span></p>
    <h1><c:out value="${don.titre}" /> <span class="badge s-${don.statut}">${don.statut.libelle}</span></h1>
  </div>
  <div class="actions">
    <c:if test="${(estDonateur and s == 'PROPOSE') or moi.admin}">
      <c:if test="${s == 'PROPOSE' or moi.admin}">
        <a class="btn btn-secondaire btn-petit anime" href="${ctx}/dons/modifier?id=${don.id}"><svg class="ic trace"><use href="#i-modifier"/></svg>Modifier</a>
      </c:if>
      <form method="post" action="${ctx}/dons/supprimer" onsubmit="return confirm('Supprimer définitivement ce don ?')">
        <input type="hidden" name="csrf" value="${csrf}">
        <input type="hidden" name="id" value="${don.id}">
        <button class="btn btn-danger btn-petit anime" type="submit"><svg class="ic saut"><use href="#i-corbeille"/></svg>Supprimer</button>
      </form>
    </c:if>
  </div>
</div>

<c:if test="${s != 'REFUSE' and s != 'EXPIRE'}">
<section class="carte" style="padding-bottom:4px">
  <ol class="etapes" aria-label="Avancement du don" data-progres="${(rang - 1) / 5}">
    <li class="${rang > 1 ? 'fait' : (rang == 1 ? 'courant' : '')}">Proposé</li>
    <li class="${rang > 2 ? 'fait' : (rang == 2 ? 'courant' : '')}">Validé</li>
    <li class="${rang > 3 ? 'fait' : (rang == 3 ? 'courant' : '')}">Affecté</li>
    <li class="${rang > 4 ? 'fait' : (rang == 4 ? 'courant' : '')}">Récupéré</li>
    <li class="${rang > 5 ? 'fait' : (rang == 5 ? 'courant' : '')}">Livré</li>
    <li class="${rang == 6 ? 'fait' : ''}">Confirmé</li>
  </ol>
</section>
</c:if>

<c:if test="${s == 'REFUSE'}">
  <div class="alerte alerte-erreur"><svg class="ic"><use href="#i-x"/></svg><span><strong>Don refusé&nbsp;:</strong> <c:out value="${don.motifRefus}" /></span></div>
</c:if>
<c:if test="${s == 'EXPIRE'}">
  <div class="alerte alerte-info"><svg class="ic"><use href="#i-horloge"/></svg><span>Ce don a expiré le ${g:date(don.dateLimite)}&nbsp;: aucun bénévole n'a pu s'en charger à temps.</span></div>
</c:if>
<c:if test="${s == 'LITIGE'}">
  <div class="alerte alerte-erreur"><svg class="ic"><use href="#i-alerte"/></svg><span><strong>Litige en cours.</strong> Le bénéficiaire a signalé un problème. L'administrateur examine la situation.</span></div>
</c:if>

<div class="deux-colonnes">
  <div>
    <section class="carte" data-reveal>
      <div class="galerie">
        <c:forEach var="p" items="${don.photos}">
          <figure>
            <a href="${ctx}/photo?id=${p.id}" target="_blank" rel="noopener"><img src="${ctx}/photo?id=${p.id}" alt="${p.type.libelle}" loading="lazy"></a>
            <figcaption>${p.type.libelle} · ${g:date(p.dateAjout)}</figcaption>
          </figure>
        </c:forEach>
      </div>
      <c:if test="${not empty don.description}">
        <p style="margin:16px 0 0;white-space:pre-line"><c:out value="${don.description}" /></p>
      </c:if>
    </section>

    <section class="carte" data-reveal>
      <div class="carte-tete"><h2><svg class="ic"><use href="#i-info"/></svg>Informations</h2></div>
      <dl class="infos">
        <dt><svg class="ic"><use href="#i-colis"/></svg>Quantité</dt><dd><c:out value="${empty don.quantite ? '-' : don.quantite}" /></dd>
        <dt><svg class="ic"><use href="#i-colis"/></svg>Poids</dt><dd>${don.poidsKg}&nbsp;kg</dd>
        <dt><svg class="ic"><use href="#i-lieu"/></svg>Adresse</dt><dd><c:out value="${don.adresseRecuperation}" /> (gouvernorat de ${don.gouvernorat.libelle})</dd>
        <c:if test="${not empty don.beneficiaire}"><dt><svg class="ic"><use href="#i-camion"/></svg>Livraison à</dt><dd><c:out value="${don.beneficiaire.ville}" /></dd></c:if>
        <dt><svg class="ic"><use href="#i-tel"/></svg>Téléphone</dt><dd><a href="tel:${fn:escapeXml(don.telephoneContact)}"><c:out value="${don.telephoneContact}" /></a></dd>
        <dt><svg class="ic"><use href="#i-profil"/></svg>Donateur</dt><dd><c:out value="${don.donateur.nomComplet}" /></dd>
        <dt><svg class="ic"><use href="#i-calendrier"/></svg>Disponible jusqu'au</dt><dd>${g:date(don.dateLimite)}</dd>
        <c:if test="${not empty don.association}">
          <dt><svg class="ic"><use href="#i-association"/></svg>Association</dt><dd><c:out value="${don.association.nom}" /> (<c:out value="${don.association.ville}" />)</dd>
        </c:if>
        <c:if test="${not empty don.beneficiaire and (moi.admin or estTransporteur)}">
          <dt><svg class="ic"><use href="#i-beneficiaire"/></svg>Bénéficiaire</dt><dd><c:out value="${don.beneficiaire.nom}" /> · <c:out value="${don.beneficiaire.adresse}" />, <c:out value="${don.beneficiaire.ville}" /></dd>
        </c:if>
      </dl>
    </section>

  </div>

  <div>
    <%-- ===== Administrateur : validation / refus ===== --%>
    <c:if test="${moi.admin and s == 'PROPOSE'}">
      <section class="carte accent" data-reveal="droite">
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-bouclier"/></svg>Valider le don</h2></div>
        <form method="post" action="${ctx}/admin/dons/valider">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${don.id}">
          <div class="champ">
            <label for="associationId" class="obligatoire">Association partenaire</label>
            <select id="associationId" name="associationId" required>
              <option value="">Choisir…</option>
              <c:forEach var="a" items="${associations}">
                <option value="${a.id}" ${a.ville == don.gouvernorat.libelle ? 'selected' : ''}><c:out value="${a.nom}" /> · <c:out value="${a.ville}" /></option>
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
          <button class="btn btn-bloc anime" type="submit"><svg class="ic saut"><use href="#i-ok"/></svg>Valider</button>
        </form>
      </section>
      <section class="carte" data-reveal="droite">
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-x"/></svg>Refuser</h2></div>
        <form method="post" action="${ctx}/admin/dons/refuser">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${don.id}">
          <div class="champ">
            <label for="motif" class="obligatoire">Motif (envoyé au donateur)</label>
            <textarea id="motif" name="motif" required maxlength="500"></textarea>
          </div>
          <button class="btn btn-danger btn-bloc" type="submit">Refuser le don</button>
        </form>
      </section>
    </c:if>

    <%-- ===== Administrateur : demandes recues, ou attribution a une famille sans compte ===== --%>
    <c:if test="${moi.admin and don.ouvertAuxDemandes}">
      <section class="carte accent" data-reveal="droite">
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-beneficiaire"/></svg>Demandes reçues</h2></div>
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
      </section>
    </c:if>

    <c:if test="${moi.admin and s == 'LITIGE'}">
      <section class="carte accent" data-reveal="droite">
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-alerte"/></svg>Clore le litige</h2></div>
        <form method="post" action="${ctx}/admin/dons/litige">
          <input type="hidden" name="csrf" value="${csrf}">
          <input type="hidden" name="id" value="${don.id}">
          <div class="champ">
            <label for="decision" class="obligatoire">Décision</label>
            <textarea id="decision" name="decision" required maxlength="500" placeholder="Ex : appel du bénéficiaire, la roue a été réparée par l'association."></textarea>
          </div>
          <button class="btn btn-bloc" type="submit">Clore et confirmer le don</button>
        </form>
      </section>
    </c:if>

    <%-- ===== Bénévole : accepter la mission ===== --%>
    <c:if test="${don.pretATransporter and not estDonateur and not moi.admin}">
      <section class="carte accent" data-reveal="droite">
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-camion"/></svg>Transporter ce don</h2></div>
        <c:choose>
          <c:when test="${moi.suspendu}">
            <p class="muted">Votre compte transporteur est suspendu le temps que l'administrateur examine un litige.</p>
          </c:when>
          <c:when test="${not aDesVehicules}">
            <p class="muted">Pour transporter un don, <a href="${ctx}/profil">ajoutez d'abord un véhicule</a> à votre profil.</p>
          </c:when>
          <c:when test="${empty vehiculesCompatibles}">
            <p class="muted">Ce don pèse <strong>${don.poidsKg}&nbsp;kg</strong>&nbsp;: aucun de vos véhicules n'a une capacité suffisante.</p>
          </c:when>
          <c:otherwise>
            <form method="post" action="${ctx}/missions/accepter">
              <input type="hidden" name="csrf" value="${csrf}">
              <input type="hidden" name="donId" value="${don.id}">
              <div class="champ">
                <label for="vehiculeId">Avec quel véhicule&nbsp;?</label>
                <select id="vehiculeId" name="vehiculeId">
                  <c:forEach var="v" items="${vehiculesCompatibles}"><option value="${v.id}"><c:out value="${v.libelle}" /></option></c:forEach>
                </select>
              </div>
              <button class="btn btn-accent btn-bloc btn-grand anime" type="submit"><svg class="ic roule"><use href="#i-camion"/></svg>J'accepte la mission</button>
            </form>
          </c:otherwise>
        </c:choose>
      </section>
    </c:if>

    <%-- ===== Mission ===== --%>
    <c:if test="${not empty mission}">
      <section class="carte" data-reveal="droite">
        <div class="carte-tete"><h2><svg class="ic"><use href="#i-camion"/></svg>Transport</h2></div>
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
          <a class="btn btn-secondaire btn-bloc anime" style="margin-top:16px" href="${ctx}/missions/detail?id=${mission.id}">Ouvrir la mission<svg class="ic glisse-auto"><use href="#i-fleche"/></svg></a>
        </c:if>
      </section>
    </c:if>
    <section class="carte" data-reveal="droite">
      <div class="carte-tete"><h2><svg class="ic"><use href="#i-horloge"/></svg>Historique</h2></div>
      <ul class="journal">
        <c:forEach var="h" items="${don.historique}">
          <li>
            <span class="badge s-${h.nouveauStatut}">${h.nouveauStatut.libelle}</span>
            <strong><c:out value="${h.acteur}" /></strong>
            <c:if test="${not empty h.commentaire}"> · <span class="muted"><c:out value="${h.commentaire}" /></span></c:if>
            <div class="quand">${g:date(h.date)}</div>
          </li>
        </c:forEach>
      </ul>
    </section>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
