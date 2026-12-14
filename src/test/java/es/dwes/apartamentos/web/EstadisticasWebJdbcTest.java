package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "jdbc". */
class EstadisticasWebJdbcTest extends EstadisticasWebTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
