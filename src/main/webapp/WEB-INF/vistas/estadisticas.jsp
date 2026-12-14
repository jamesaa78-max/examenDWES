<%-- Vista (ya hecha): estadísticas con tres indicadores (KPI). Recibe «estadisticas» (EstadisticasDto). --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="titulo" value="Estadísticas"/><c:set var="seccion" value="estadisticas"/>
<%@ include file="/WEB-INF/vistas/_cabecera.jspf" %>
<div class="cabecera"><h1><t:icono nombre="chart-column"/> Estadísticas</h1></div>
<p class="subtitulo">Tres indicadores para ver cómo va el negocio de un vistazo.</p>

<div class="kpis">
  <section class="tarjeta kpi" aria-labelledby="kpi1">
    <div class="titulo" id="kpi1"><t:icono nombre="bed-double"/> Ocupación · próximos ${estadisticas.diasVentana} días</div>
    <div class="valor" id="kpi-ocupacion">${estadisticas.ocupacionPorcentaje} %</div>
    <div class="barra"><span style="width: ${estadisticas.ocupacionPorcentaje}%"></span></div>
    <div class="detalle">${estadisticas.nochesOcupadas} noches reservadas de ${estadisticas.apartamentos * estadisticas.diasVentana} disponibles</div>
  </section>
  <section class="tarjeta kpi" aria-labelledby="kpi2">
    <div class="titulo" id="kpi2"><t:icono nombre="banknote"/> Ingresos por reservas</div>
    <div class="valor" id="kpi-ingresos">${estadisticas.ingresos} €</div>
    <div class="detalle">${estadisticas.reservasConfirmadas} reservas confirmadas · ${estadisticas.reservasCanceladas} canceladas</div>
  </section>
  <section class="tarjeta kpi" aria-labelledby="kpi3">
    <div class="titulo" id="kpi3"><t:icono nombre="percent"/> Coste de servicios sobre ingresos</div>
    <div class="valor" id="kpi-coste">${estadisticas.costeSobreIngresosPorcentaje} %</div>
    <div class="barra aviso-barra"><span style="width: ${estadisticas.costeSobreIngresosPorcentaje > 100 ? 100 : estadisticas.costeSobreIngresosPorcentaje}%"></span></div>
    <div class="detalle">${estadisticas.costeServicios} € pagados a trabajadores</div>
  </section>
</div>

<h2>Tiempo de servicios por apartamento</h2>
<c:choose>
  <c:when test="${empty estadisticas.minutosPorApartamento}"><div class="vacio"><t:icono nombre="wrench"/>Todavía no hay servicios.</div></c:when>
  <c:otherwise>
    <table>
      <thead><tr><th>Apartamento</th><th class="num">Minutos</th></tr></thead>
      <tbody>
      <c:forEach var="fila" items="${estadisticas.minutosPorApartamento}">
        <tr class="minutos"><td><c:out value="${fila.key}"/></td><td class="num">${fila.value}</td></tr>
      </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>

<h2>Beneficio estimado</h2>
<%-- Gráfica de barras sin librerías (solo HTML + CSS): el eje se ajusta al valor mayor (EscalaGrafica) --%>
<c:set var="eje" value="${estadisticas.ejeY}"/>
<c:set var="tope" value="${eje[eje.size() - 1]}"/>
<c:set var="hIngresos" value="${estadisticas.ingresos * 100 / tope}"/>
<c:set var="hGastos" value="${estadisticas.costeServicios * 100 / tope}"/>
<c:set var="hBeneficio" value="${(estadisticas.beneficio.signum() < 0 ? -estadisticas.beneficio : estadisticas.beneficio) * 100 / tope}"/>
<div class="beneficio">
  <section class="tarjeta resultado" aria-label="Beneficio estimado">
    <div class="fila"><span><t:icono nombre="banknote"/> Ingresos</span><span class="num" id="res-ingresos">${estadisticas.ingresos} €</span></div>
    <div class="fila"><span><t:icono nombre="wrench"/> Gastos (servicios)</span><span class="num" id="res-gastos">− ${estadisticas.costeServicios} €</span></div>
    <div class="fila total ${estadisticas.beneficio.signum() < 0 ? 'negativo' : 'positivo'}"><span>Beneficio estimado</span><span class="num" id="res-beneficio">${estadisticas.beneficio} €</span></div>
  </section>
  <figure class="tarjeta grafica" id="grafica-beneficio" aria-label="Gráfica: ingresos, gastos y beneficio estimado, en euros">
    <div class="plot">
      <div class="area">
        <c:forEach var="marca" items="${eje}">
          <div class="linea" style="bottom: ${marca * 100 / tope}%"><span class="tick">${marca}</span></div>
        </c:forEach>
        <div class="barras">
          <div class="col"><div class="barra-v ingresos" style="height: ${hIngresos}%"><span class="cifra">${estadisticas.ingresos} €</span></div></div>
          <div class="col"><div class="barra-v gastos" style="height: ${hGastos}%"><span class="cifra">${estadisticas.costeServicios} €</span></div></div>
          <div class="col"><div class="barra-v ${estadisticas.beneficio.signum() < 0 ? 'perdida' : 'beneficio-ok'}" style="height: ${hBeneficio}%"><span class="cifra">${estadisticas.beneficio} €</span></div></div>
        </div>
      </div>
      <div class="etiquetas"><span>Ingresos</span><span>Gastos</span><span>Beneficio</span></div>
      <div class="unidad">Eje vertical en €</div>
    </div>
  </figure>
</div>
<%@ include file="/WEB-INF/vistas/_pie.jspf" %>
