<%-- Vista (ya hecha): resumen de servicios de un trabajador y formulario de registro.
     Recibe «resumen» (ResumenTrabajadorDto), «trabajadorId», «apartamentos» (para el desplegable) y, si hay fallos, «errores». --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Servicios"/><c:set var="seccion" value="trabajadores"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera">
  <h1><t:icono nombre="wrench"/> Servicios de <c:out value="${resumen.trabajador}"/></h1>
  <a class="btn btn-sec" href="${pageContext.request.contextPath}/trabajadores"><t:icono nombre="arrow-left"/> Trabajadores</a>
</div>
<c:choose>
  <c:when test="${empty resumen.servicios}"><div class="vacio"><t:icono nombre="wrench"/>Este trabajador no tiene servicios.</div></c:when>
  <c:otherwise>
    <table>
      <thead><tr><th>Apartamento</th><th>Servicio</th><th class="num">Minutos</th><th class="num">Coste</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="s" items="${resumen.servicios}">
        <tr class="servicio">
          <td><c:out value="${s.apartamento}"/></td>
          <td><c:out value="${s.nombreServicio}"/></td>
          <td class="num">${s.minutos}</td>
          <td class="num">${s.coste} €</td>
          <td><div class="acciones"><a class="btn btn-sec btn-icono" href="${pageContext.request.contextPath}/servicios/editar?id=${s.id}" title="Editar" aria-label="Editar servicio ${s.id}"><t:icono nombre="pencil"/></a></div></td>
        </tr>
      </c:forEach>
      <tr class="totales"><td colspan="2">Total</td><td class="num" id="minutos">${resumen.minutosTotales}</td><td class="num" id="coste">${resumen.costeTotal} €</td><td></td></tr>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>

<h2>Registrar un servicio</h2>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<form method="post" action="${pageContext.request.contextPath}/servicios" class="formulario">
  <input type="hidden" name="trabajador" value="${trabajadorId}">
  <label class="ancho">Apartamento
    <select name="apartamento">
      <c:forEach var="a" items="${apartamentos}">
        <option value="${a.id}" ${param.apartamento eq a.id.toString() ? 'selected' : ''}><c:out value="${a.nombre}"/></option>
      </c:forEach>
    </select></label>
  <label>Servicio <input type="text" name="nombreServicio" value="<c:out value='${param.nombreServicio}'/>" placeholder="Limpieza, lavandería, llaves…"></label>
  <label>Minutos <small>De 1 a 480</small><input type="text" name="minutos" value="<c:out value='${param.minutos}'/>"></label>
  <div class="pie"><button type="submit" class="btn"><t:icono nombre="plus"/> Registrar</button></div>
</form>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
