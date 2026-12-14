<%-- Vista (ya hecha): formulario de reserva. «apartamentos» para el desplegable; «item» (ReservaDto) solo al editar
     (entonces el apartamento no se cambia); «errores» si hay fallos. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Reserva"/><c:set var="seccion" value="reservas"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera"><h1><t:icono nombre="calendar-days"/> <c:out value="${empty item ? 'Nueva reserva' : 'Editar reserva'}"/></h1></div>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<c:set var="enviado" value="${not empty paramValues.entrada or not empty paramValues.salida or not empty paramValues.huespedes}"/>
<form method="post" action="${pageContext.request.contextPath}/reservas/form" class="formulario">
  <input type="hidden" name="id" value="<c:out value='${item.id}'/>">
  <c:choose>
    <c:when test="${not empty item}">
      <input type="hidden" name="apartamento" value="${item.apartamentoId}">
      <label class="ancho">Apartamento <input type="text" value="<c:out value='${item.apartamento}'/>" disabled></label>
    </c:when>
    <c:otherwise>
      <label class="ancho">Apartamento
        <select name="apartamento">
          <c:forEach var="a" items="${apartamentos}">
            <option value="${a.id}" ${param.apartamento eq a.id.toString() ? 'selected' : ''}><c:out value="${a.nombre}"/> (${a.plazas} plazas, ${a.precioNoche} €/noche)</option>
          </c:forEach>
        </select></label>
    </c:otherwise>
  </c:choose>
  <label>Entrada <small>AAAA-MM-DD</small>
    <input type="text" name="entrada" value="<c:out value='${enviado ? param.entrada : item.entrada}'/>"></label>
  <label>Salida <small>AAAA-MM-DD</small>
    <input type="text" name="salida" value="<c:out value='${enviado ? param.salida : item.salida}'/>"></label>
  <label>Huéspedes
    <input type="text" name="huespedes" value="<c:out value='${enviado ? param.huespedes : item.huespedes}'/>"></label>
  <div class="pie">
    <button type="submit" class="btn"><t:icono nombre="save"/> Guardar</button>
    <a class="btn btn-sec" href="${pageContext.request.contextPath}/reservas"><t:icono nombre="x"/> Cancelar</a>
  </div>
</form>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
