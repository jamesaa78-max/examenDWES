<%-- Vista (ya hecha): lista de reservas (todas o las de un apartamento). Recibe «reservas» (lista de ReservaDto), «apartamentos»
     (para el filtro) y, si se filtra, «apartamento» (ApartamentoDto) e «ingresos». Si hay fallos, «errores». --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Reservas"/><c:set var="seccion" value="reservas"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera">
  <h1><t:icono nombre="calendar-days"/> <c:choose>
    <c:when test="${not empty apartamento}">Reservas de <c:out value="${apartamento.nombre}"/></c:when>
    <c:otherwise>Reservas</c:otherwise></c:choose></h1>
  <a class="btn" href="${pageContext.request.contextPath}/reservas/form${not empty apartamento ? '?apartamento=' : ''}${apartamento.id}"><t:icono nombre="plus"/> Nueva reserva</a>
</div>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<form method="get" action="${pageContext.request.contextPath}/reservas" class="filtro">
  <label>Apartamento
    <select name="apartamento">
      <option value="">Todos</option>
      <c:forEach var="a" items="${apartamentos}">
        <option value="${a.id}" ${apartamento.id eq a.id ? 'selected' : ''}><c:out value="${a.nombre}"/></option>
      </c:forEach>
    </select></label>
  <button type="submit" class="btn btn-sec"><t:icono nombre="search"/> Filtrar</button>
  <c:if test="${not empty ingresos}">
    <span class="badge" style="margin-left:auto"><t:icono nombre="euro"/> Ingresos confirmados: <strong id="ingresos">${ingresos} €</strong></span>
  </c:if>
</form>
<c:choose>
  <c:when test="${empty reservas}"><div class="vacio"><t:icono nombre="calendar-days"/>No hay reservas.</div></c:when>
  <c:otherwise>
    <table>
      <thead><tr><th>Apartamento</th><th>Entrada</th><th>Salida</th><th class="num">Noches</th><th class="num">Huéspedes</th><th>Estado</th><th class="num">Importe</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="r" items="${reservas}">
        <tr class="reserva ${r.estado eq 'CANCELADA' ? 'cancelada' : ''}">
          <td><c:out value="${r.apartamento}"/></td>
          <td>${r.entrada}</td><td>${r.salida}</td><td class="num">${r.noches}</td><td class="num">${r.huespedes}</td>
          <td><c:choose>
            <c:when test="${r.estado eq 'CONFIRMADA'}"><span class="badge"><t:icono nombre="check"/> Confirmada</span></c:when>
            <c:otherwise><span class="badge badge-cancelada"><t:icono nombre="ban"/> Cancelada</span></c:otherwise></c:choose></td>
          <td class="num">${r.importe} €</td>
          <td><div class="acciones">
            <c:if test="${r.estado eq 'CONFIRMADA'}">
              <a class="btn btn-sec btn-icono" href="${pageContext.request.contextPath}/reservas/form?id=${r.id}" title="Editar" aria-label="Editar reserva ${r.id}"><t:icono nombre="pencil"/></a>
              <form method="post" action="${pageContext.request.contextPath}/reservas/cancelar" class="en-linea"
                    onsubmit="return confirm('¿Cancelar la reserva?')">
                <input type="hidden" name="reserva" value="${r.id}">
                <button type="submit" class="btn btn-sec btn-icono" title="Cancelar reserva" aria-label="Cancelar reserva ${r.id}"><t:icono nombre="ban"/></button>
              </form>
            </c:if>
            <c:if test="${r.estado eq 'CANCELADA'}">
              <form method="post" action="${pageContext.request.contextPath}/reservas" class="en-linea"
                    onsubmit="return confirm('¿Borrar la reserva?')">
                <input type="hidden" name="id" value="${r.id}">
                <button type="submit" class="btn btn-peligro btn-icono" title="Borrar" aria-label="Borrar reserva ${r.id}"><t:icono nombre="trash-2"/></button>
              </form>
            </c:if>
          </div></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
