<%-- Vista (ya hecha): formulario de apartamento. «item» (ApartamentoDto) solo al editar; «errores» si hay fallos. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Apartamento"/><c:set var="seccion" value="apartamentos"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera"><h1><t:icono nombre="building-2"/> <c:out value="${empty item ? 'Nuevo apartamento' : 'Editar apartamento'}"/></h1></div>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<form method="post" action="${pageContext.request.contextPath}/apartamentos/form" class="formulario">
  <input type="hidden" name="id" value="<c:out value='${empty paramValues.nombre ? item.id : param.id}'/>">
  <label class="ancho">Nombre <small>No se puede repetir</small>
    <input type="text" name="nombre" value="<c:out value='${empty paramValues.nombre ? item.nombre : param.nombre}'/>"></label>
  <label>Ciudad <input type="text" name="ciudad" value="<c:out value='${empty paramValues.nombre ? item.ciudad : param.ciudad}'/>"></label>
  <label>Plazas <small>De 1 a 20</small>
    <input type="text" name="plazas" value="<c:out value='${empty paramValues.nombre ? item.plazas : param.plazas}'/>"></label>
  <label>Precio por noche (€)
    <input type="text" name="precioNoche" value="<c:out value='${empty paramValues.nombre ? item.precioNoche : param.precioNoche}'/>"></label>
  <label class="casilla"><input type="checkbox" name="petFriendly" ${(empty paramValues.nombre ? item.petFriendly : not empty paramValues.petFriendly) ? 'checked' : ''}>
    <t:icono nombre="paw-print"/> Admite mascotas</label>
  <div class="pie">
    <button type="submit" class="btn"><t:icono nombre="save"/> Guardar</button>
    <a class="btn btn-sec" href="${pageContext.request.contextPath}/apartamentos"><t:icono nombre="x"/> Cancelar</a>
  </div>
</form>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
