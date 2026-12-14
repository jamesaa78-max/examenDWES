<%-- Vista (ya hecha): buscador de apartamentos libres.
     Recibe «disponibles» (lista de DisponibleDto) SOLO si se ha buscado, y «errores» si hay fallos. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Disponibilidad"/><c:set var="seccion" value="reservas"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera">
  <h1><t:icono nombre="calendar-days"/> Disponibilidad</h1>
  <a class="btn btn-sec" href="${pageContext.request.contextPath}/reservas"><t:icono nombre="arrow-left"/> Reservas</a>
</div>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<form method="get" action="${pageContext.request.contextPath}/disponibilidad" class="formulario">
  <label>Entrada <input type="date" name="entrada" value="<c:out value='${param.entrada}'/>"></label>
  <label>Salida <input type="date" name="salida" value="<c:out value='${param.salida}'/>"></label>
  <label>Huéspedes <input type="text" name="huespedes" value="<c:out value='${param.huespedes}'/>"></label>
  <div class="pie"><button type="submit" class="btn"><t:icono nombre="calendar-days"/> Buscar</button></div>
</form>
<c:if test="${disponibles != null}">
  <c:choose>
    <c:when test="${empty disponibles}"><div class="vacio"><t:icono nombre="building-2"/>No hay apartamentos libres para esas fechas.</div></c:when>
    <c:otherwise>
      <table>
        <thead><tr><th>Apartamento</th><th>Ciudad</th><th class="num">Plazas</th><th class="num">Noches</th><th class="num">Total</th><th class="num">Noches ya vendidas</th></tr></thead>
        <tbody>
        <c:forEach var="d" items="${disponibles}">
          <tr class="disponible">
            <td><c:out value="${d.nombre}"/></td>
            <td><c:out value="${d.ciudad}"/></td>
            <td class="num">${d.plazas}</td>
            <td class="num">${d.noches}</td>
            <td class="num total">${d.total} €</td>
            <td class="num vendidas">${d.nochesConfirmadas}</td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
      <form method="post" action="${pageContext.request.contextPath}/disponibilidad" class="formulario">
        <input type="hidden" name="entrada" value="<c:out value='${param.entrada}'/>">
        <input type="hidden" name="salida" value="<c:out value='${param.salida}'/>">
        <input type="hidden" name="huespedes" value="<c:out value='${param.huespedes}'/>">
        <div class="pie"><button type="submit" class="btn"><t:icono nombre="plus"/> Reservar el más barato</button></div>
      </form>
    </c:otherwise>
  </c:choose>
</c:if>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
