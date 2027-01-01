<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Merci" />
<c:set var="layout" value="centre" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="boite-centre" style="position:relative">
      <div class="confettis" aria-hidden="true"></div>
      <svg class="coche" viewBox="0 0 100 100" aria-hidden="true">
        <circle class="fond" cx="50" cy="50" r="44"/><circle cx="50" cy="50" r="46" transform="rotate(-90 50 50)"/><path d="M30 52 l13 13 l27 -29"/>
      </svg>
      <h1>Merci, c'est confirmé&nbsp;!</h1>
      <p>La réception de «&nbsp;<c:out value="${don.titre}" />&nbsp;» est enregistrée. Le donateur est prévenu.</p>
  <p><a class="btn" href="${ctx}/missions">Mes missions</a></p>
  <p class="arabe" lang="ar" dir="rtl" style="font-size:1.8rem;color:var(--teal-700);margin:8px 0 0">شكرا</p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
