<%-- Vista (ya hecha): todos los servicios. Recibe «servicios» (lista de ServicioDto). --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Servicios"/><c:set var="seccion" value="servicios"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera">
  <h1><t:icono nombre="wrench"/> Servicios</h1>
  <a class="btn" href="${pageContext.request.contextPath}/trabajadores"><t:icono nombre="plus"/> Registrar un servicio</a>
</div>
<p class="subtitulo">Para registrar un servicio nuevo, entra en los servicios del trabajador que lo ha hecho.</p>
<c:choose>
  <c:when test="${empty servicios}"><div class="vacio"><t:icono nombre="wrench"/>No hay servicios.</div></c:when>
  <c:otherwise>
    <table>
      <thead><tr><th>Trabajador</th><th>Apartamento</th><th>Servicio</th><th class="num">Minutos</th><th class="num">Coste</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="s" items="${servicios}">
        <tr class="servicio">
          <td><a href="${pageContext.request.contextPath}/servicios?trabajador=${s.trabajadorId}"><c:out value="${s.trabajador}"/></a></td>
          <td><c:out value="${s.apartamento}"/></td>
          <td><c:out value="${s.nombreServicio}"/></td>
          <td class="num">${s.minutos}</td>
          <td class="num">${s.coste} €</td>
          <td><div class="acciones">
            <a class="btn btn-sec btn-icono" href="${pageContext.request.contextPath}/servicios/editar?id=${s.id}" title="Editar" aria-label="Editar servicio ${s.id}"><t:icono nombre="pencil"/></a>
            <form method="post" action="${pageContext.request.contextPath}/servicios/todos" class="en-linea"
                  onsubmit="return confirm('¿Borrar el servicio?')">
              <input type="hidden" name="id" value="${s.id}">
              <button type="submit" class="btn btn-peligro btn-icono" title="Borrar" aria-label="Borrar servicio ${s.id}"><t:icono nombre="trash-2"/></button>
            </form>
          </div></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
