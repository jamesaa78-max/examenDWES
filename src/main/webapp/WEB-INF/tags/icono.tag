<%-- Un icono de Lucide del sprite /iconos.svg (ya hecho). Uso: <t:icono nombre="pencil"/> --%>
<%@ tag body-content="empty" %>
<%@ attribute name="nombre" required="true" %>
<svg class="icono" aria-hidden="true" focusable="false"><use href="${pageContext.request.contextPath}/iconos.svg#${nombre}"/></svg>
