package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "jdbc". */
class ApartamentosWebJdbcTest extends ApartamentosWebTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
