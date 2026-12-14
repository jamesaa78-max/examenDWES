package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "jdbc". */
class ServiciosTodosWebJdbcTest extends ServiciosTodosWebTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
