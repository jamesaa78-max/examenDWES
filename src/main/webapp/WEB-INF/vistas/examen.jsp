<%-- Vista (ya hecha): los botones que cargan los datos de cada apartado del examen. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Datos del examen"/><c:set var="seccion" value="examen"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera">
  <h1><t:icono nombre="lock"/> Datos del examen</h1>
  <a class="btn btn-sec" href="${pageContext.request.contextPath}/disponibilidad"><t:icono nombre="search"/> Disponibilidad</a>
</div>
<c:if test="${not empty hecho}"><div class="aviso aviso-ok" role="status"><t:icono nombre="circle-check"/> <c:out value="${hecho}"/> Vuelve a lanzar los tests.</div></c:if>
<c:if test="${not empty fallo}"><div class="aviso aviso-error" role="alert"><t:icono nombre="triangle-alert"/> <c:out value="${fallo}"/></div></c:if>
<p>Antes de empezar cada apartado, carga sus datos. Cada carga cambia lo que hay en la
   base de datos, así que cambia lo que tienen que devolver tus métodos: <strong>los tests de los apartados anteriores tienen que seguir pasando</strong>.
   Cargar otra vez el apartado A vuelve a empezar de cero.</p>
<table>
  <thead><tr><th>Apartado</th><th>Estado</th><th>Carga</th></tr></thead>
  <tbody>
  <c:forEach var="paso" items="a,b,c">
    <tr>
      <td>Apartado ${paso.toUpperCase()}</td>
      <td id="estado-${paso}">${cargados.contains(paso) ? 'Cargado' : 'Sin cargar'}</td>
      <td>
        <form method="post" action="${pageContext.request.contextPath}/examen" class="acciones">
          <input type="hidden" name="paso" value="${paso}">
          <button type="submit" class="btn"><t:icono nombre="plus"/> Cargar datos del apartado ${paso.toUpperCase()}</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  </tbody>
</table>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
