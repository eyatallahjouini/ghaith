<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Notifications" />
<c:set var="menu" value="notifications" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="entete-page">
  <h1>Notifications</h1>
  <c:if test="${nbNotifs > 0}">
    <form method="post" action="${ctx}/notifications">
      <input type="hidden" name="csrf" value="${csrf}">
      <button class="btn btn-secondaire btn-petit" type="submit">Tout marquer comme lu</button>
    </form>
  </c:if>
</div>

<div class="carte">
  <c:choose>
    <c:when test="${empty notifications}"><p class="vide">Aucune notification pour l'instant.</p></c:when>
    <c:otherwise>
      <ul class="journal">
        <c:forEach var="n" items="${notifications}">
          <li>
            <a href="${ctx}/notifications/ouvrir?id=${n.id}" style="${n.lue ? 'color:inherit' : 'font-weight:600'}"><c:out value="${n.message}" /></a>
            <c:if test="${not n.lue}"> <span class="pastille">nouveau</span></c:if>
            <div class="quand">${g:date(n.dateCreation)}</div>
          </li>
        </c:forEach>
      </ul>
    </c:otherwise>
  </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
