<%-- Vista (ya hecha): editar un servicio. Recibe «item» (ServicioDto), «trabajadores», «apartamentos» y, si hay fallos, «errores». --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Editar servicio"/><c:set var="seccion" value="servicios"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera"><h1><t:icono nombre="wrench"/> Editar servicio</h1></div>
<%@ include file="/WEB-INF/vistas/_errores.jspf" %>
<c:set var="enviado" value="${not empty paramValues.nombreServicio}"/>
<c:set var="trabajadorElegido" value="${enviado ? param.trabajador : item.trabajadorId}"/>
<c:set var="apartamentoElegido" value="${enviado ? param.apartamento : item.apartamentoId}"/>
<form method="post" action="${pageContext.request.contextPath}/servicios/editar" class="formulario">
  <input type="hidden" name="id" value="${item.id}">
  <label>Trabajador
    <select name="trabajador">
      <c:forEach var="t" items="${trabajadores}">
        <option value="${t.id}" ${trabajadorElegido eq t.id.toString() ? 'selected' : ''}><c:out value="${t.nombre} ${t.apellidos}"/></option>
      </c:forEach>
    </select></label>
  <label>Apartamento
    <select name="apartamento">
      <c:forEach var="a" items="${apartamentos}">
        <option value="${a.id}" ${apartamentoElegido eq a.id.toString() ? 'selected' : ''}><c:out value="${a.nombre}"/></option>
      </c:forEach>
    </select></label>
  <label>Servicio <input type="text" name="nombreServicio" value="<c:out value='${enviado ? param.nombreServicio : item.nombreServicio}'/>"></label>
  <label>Minutos <small>De 1 a 480</small><input type="text" name="minutos" value="<c:out value='${enviado ? param.minutos : item.minutos}'/>"></label>
  <div class="pie">
    <button type="submit" class="btn"><t:icono nombre="save"/> Guardar</button>
    <a class="btn btn-sec" href="${pageContext.request.contextPath}/servicios/todos"><t:icono nombre="x"/> Cancelar</a>
  </div>
</form>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
