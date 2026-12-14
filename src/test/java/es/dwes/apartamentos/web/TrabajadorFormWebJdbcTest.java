package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "jdbc". */
class TrabajadorFormWebJdbcTest extends TrabajadorFormWebTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
