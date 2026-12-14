package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "jdbc". */
class ReservaFormWebJdbcTest extends ReservaFormWebTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
