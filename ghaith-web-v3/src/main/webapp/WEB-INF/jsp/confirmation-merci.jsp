<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Merci" />
<c:set var="layout" value="centre" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="boite-centre" style="position:relative">
  <c:choose>
    <c:when test="${recu}">
      <div class="confettis" aria-hidden="true"></div>
      <svg class="coche" viewBox="0 0 100 100" aria-hidden="true">
        <circle class="fond" cx="50" cy="50" r="44"/><circle cx="50" cy="50" r="46" transform="rotate(-90 50 50)"/><path d="M30 52 l13 13 l27 -29"/>
      </svg>
      <h1>Merci, c'est confirmé&nbsp;!</h1>
      <p>La réception de «&nbsp;<c:out value="${don.titre}" />&nbsp;» est enregistrée. Le donateur et le bénévole sont prévenus.</p>
    </c:when>
    <c:otherwise>
      <img class="symbole" src="${ctx}/assets/brand/ghaith-symbol.svg" alt="" width="57" height="76">
      <h1>Problème signalé</h1>
      <p>L'équipe Ghaith et votre association vont vous recontacter rapidement au sujet de «&nbsp;<c:out value="${don.titre}" />&nbsp;».</p>
    </c:otherwise>
  </c:choose>
  <p class="arabe" lang="ar" dir="rtl" style="font-size:1.8rem;color:var(--teal-700);margin:8px 0 0">شكرا</p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
