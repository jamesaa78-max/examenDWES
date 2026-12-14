package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class ReservaFormWebMemoriaTest extends ReservaFormWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
