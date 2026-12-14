package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class EstadisticasWebMemoriaTest extends EstadisticasWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
