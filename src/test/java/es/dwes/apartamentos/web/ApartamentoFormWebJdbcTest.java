package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "jdbc". */
class ApartamentoFormWebJdbcTest extends ApartamentoFormWebTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
