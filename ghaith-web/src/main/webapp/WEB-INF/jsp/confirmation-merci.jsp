<%@ include file="/WEB-INF/jspf/init.jspf" %>
<c:set var="pageTitle" value="Merci" />
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="carte boite-auth" style="text-align:center;max-width:520px">
  <img class="logo" src="${ctx}/assets/brand/ghaith-symbol.svg" alt="" style="height:72px">
      <h1>Merci, c'est confirmé !</h1>
      <p>La réception de « <c:out value="${don.titre}" /> » est enregistrée. Le donateur est prévenu.</p>
  <p><a class="btn" href="${ctx}/missions">Mes missions</a></p>
  <p class="arabe" lang="ar" dir="rtl" style="font-size:1.4rem;color:var(--g-teal-700)">شكرا</p>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
