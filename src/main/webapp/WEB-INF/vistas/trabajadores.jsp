<%-- Vista (ya hecha): lista de trabajadores. Recibe «trabajadores» (lista de TrabajadorDto) y, si hay fallos, «errores».
     El IBAN nunca se muestra: ni siquiera llega a la vista. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Trabajadores"/><c:set var="seccion" value="trabajadores"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera">
  <h1><t:icono nombre="users"/> Trabajadores</h1>
  <a class="btn" href="${pageContext.request.contextPath}/trabajadores/form"><t:icono nombre="plus"/> Nuevo trabajador</a>
</div>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<c:choose>
  <c:when test="${empty trabajadores}"><div class="vacio"><t:icono nombre="users"/>No hay trabajadores.</div></c:when>
  <c:otherwise>
    <table>
      <thead><tr><th>Apellidos, nombre</th><th>DNI</th><th>Dirección</th><th class="num">€/hora</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="t" items="${trabajadores}">
        <tr class="trabajador">
          <td><strong><c:out value="${t.apellidos}"/>, <c:out value="${t.nombre}"/></strong></td>
          <td><c:out value="${t.dni}"/></td>
          <td><c:out value="${t.direccion}"/></td>
          <td class="num">${t.precioHora}</td>
          <td><div class="acciones">
            <a class="btn btn-sec" href="${pageContext.request.contextPath}/servicios?trabajador=${t.id}"><t:icono nombre="wrench"/> Servicios</a>
            <a class="btn btn-sec btn-icono" href="${pageContext.request.contextPath}/trabajadores/form?id=${t.id}" title="Editar" aria-label="Editar ${t.nombre}"><t:icono nombre="pencil"/></a>
            <form method="post" action="${pageContext.request.contextPath}/trabajadores" class="en-linea"
                  onsubmit="return confirm('¿Borrar el trabajador?')">
              <input type="hidden" name="id" value="${t.id}">
              <button type="submit" class="btn btn-peligro btn-icono" title="Borrar" aria-label="Borrar ${t.nombre}"><t:icono nombre="trash-2"/></button>
            </form>
          </div></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
