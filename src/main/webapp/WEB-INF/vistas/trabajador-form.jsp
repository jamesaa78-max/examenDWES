<%-- Vista (ya hecha): formulario de trabajador. «item» (TrabajadorDto, sin IBAN) solo al editar; «errores» si hay fallos. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Trabajador"/><c:set var="seccion" value="trabajadores"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera"><h1><t:icono nombre="users"/> <c:out value="${empty item ? 'Nuevo trabajador' : 'Editar trabajador'}"/></h1></div>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<c:set var="enviado" value="${not empty paramValues.nombre}"/>
<form method="post" action="${pageContext.request.contextPath}/trabajadores/form" class="formulario">
  <input type="hidden" name="id" value="<c:out value='${enviado ? param.id : item.id}'/>">
  <label>Nombre <input type="text" name="nombre" value="<c:out value='${enviado ? param.nombre : item.nombre}'/>"></label>
  <label>Apellidos <input type="text" name="apellidos" value="<c:out value='${enviado ? param.apellidos : item.apellidos}'/>"></label>
  <label>DNI <small>8 cifras y una letra; no se puede repetir</small>
    <input type="text" name="dni" value="<c:out value='${enviado ? param.dni : item.dni}'/>"></label>
  <label>Precio por hora (€) <input type="text" name="precioHora" value="<c:out value='${enviado ? param.precioHora : item.precioHora}'/>"></label>
  <label class="ancho">Dirección <input type="text" name="direccion" value="<c:out value='${enviado ? param.direccion : item.direccion}'/>"></label>
  <label class="ancho">IBAN <small><c:out value="${empty item ? 'Obligatorio' : 'Déjalo en blanco para no cambiarlo'}"/></small>
    <input type="text" name="iban" value="<c:out value='${param.iban}'/>" autocomplete="off"></label>
  <div class="pie">
    <button type="submit" class="btn"><t:icono nombre="save"/> Guardar</button>
    <a class="btn btn-sec" href="${pageContext.request.contextPath}/trabajadores"><t:icono nombre="x"/> Cancelar</a>
  </div>
</form>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
