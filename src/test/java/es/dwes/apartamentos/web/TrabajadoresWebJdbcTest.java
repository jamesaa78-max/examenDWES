package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "jdbc". */
class TrabajadoresWebJdbcTest extends TrabajadoresWebTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
