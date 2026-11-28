<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Notifications" />
<c:set var="menu" value="notifications" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <div><h1>Notifications</h1><p class="sous">${nbNotifs > 0 ? nbNotifs : 'Aucune'} non lue(s).</p></div>
  <c:if test="${nbNotifs > 0}">
    <form method="post" action="${ctx}/notifications">
      <input type="hidden" name="csrf" value="${csrf}">
      <button class="btn btn-secondaire btn-petit anime" type="submit"><svg class="ic trace"><use href="#i-ok"/></svg>Tout marquer comme lu</button>
    </form>
  </c:if>
</div>

<section class="carte" data-reveal>
  <c:choose>
    <c:when test="${empty notifications}"><div class="etat-vide"><svg class="ic ic-xl"><use href="#i-cloche"/></svg><p>Aucune notification pour l'instant.</p></div></c:when>
    <c:otherwise>
      <ul class="journal">
        <c:forEach var="n" items="${notifications}">
          <li class="${n.lue ? '' : 'non-lu'}">
            <a href="${ctx}/notifications/ouvrir?id=${n.id}" style="${n.lue ? 'color:inherit;font-weight:400' : 'font-weight:600'}"><c:out value="${n.message}" /></a>
            <c:if test="${not n.lue}"> <span class="pastille">nouveau</span></c:if>
            <div class="quand">${g:date(n.dateCreation)}</div>
          </li>
        </c:forEach>
      </ul>
    </c:otherwise>
  </c:choose>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
