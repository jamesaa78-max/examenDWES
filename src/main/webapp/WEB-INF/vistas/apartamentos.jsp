<%-- Vista (ya hecha): lista de apartamentos. Recibe «apartamentos» (lista de ApartamentoDto), «ciudad» y, si hay fallos, «errores». --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Apartamentos"/><c:set var="seccion" value="apartamentos"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera">
  <h1><t:icono nombre="building-2"/> Apartamentos</h1>
  <a class="btn" href="${pageContext.request.contextPath}/apartamentos/form"><t:icono nombre="plus"/> Nuevo apartamento</a>
</div>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<form method="get" action="${pageContext.request.contextPath}/apartamentos" class="filtro">
  <label>Ciudad <input type="text" name="ciudad" value="<c:out value='${ciudad}'/>" placeholder="Todas"></label>
  <button type="submit" class="btn btn-sec"><t:icono nombre="search"/> Filtrar</button>
</form>
<c:choose>
  <c:when test="${empty apartamentos}"><div class="vacio"><t:icono nombre="building-2"/>No hay apartamentos.</div></c:when>
  <c:otherwise>
    <table>
      <thead><tr><th>Nombre</th><th>Ciudad</th><th class="num">Plazas</th><th class="num">Precio/noche</th><th>Mascotas</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="a" items="${apartamentos}">
        <tr class="apartamento">
          <td><a href="${pageContext.request.contextPath}/reservas?apartamento=${a.id}"><strong><c:out value="${a.nombre}"/></strong></a></td>
          <td><t:icono nombre="map-pin"/> <c:out value="${a.ciudad}"/></td>
          <td class="num">${a.plazas}</td>
          <td class="num">${a.precioNoche} €</td>
          <td><c:choose>
            <c:when test="${a.petFriendly}"><span class="badge"><t:icono nombre="paw-print"/> Sí</span></c:when>
            <c:otherwise><span class="badge badge-no">No</span></c:otherwise></c:choose></td>
          <td><div class="acciones">
            <a class="btn btn-sec btn-icono" href="${pageContext.request.contextPath}/apartamentos/form?id=${a.id}" title="Editar" aria-label="Editar ${a.nombre}"><t:icono nombre="pencil"/></a>
            <form method="post" action="${pageContext.request.contextPath}/apartamentos/cerrar" class="en-linea"
                  onsubmit="return confirm('¿Cerrar el apartamento? Se cancelarán todas sus reservas confirmadas.')">
              <input type="hidden" name="apartamento" value="${a.id}">
              <button type="submit" class="btn btn-sec btn-icono" title="Cerrar (cancela sus reservas)" aria-label="Cerrar ${a.nombre}"><t:icono nombre="lock"/></button>
            </form>
            <form method="post" action="${pageContext.request.contextPath}/apartamentos" class="en-linea"
                  onsubmit="return confirm('¿Borrar el apartamento?')">
              <input type="hidden" name="id" value="${a.id}">
              <button type="submit" class="btn btn-peligro btn-icono" title="Borrar" aria-label="Borrar ${a.nombre}"><t:icono nombre="trash-2"/></button>
            </form>
          </div></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
