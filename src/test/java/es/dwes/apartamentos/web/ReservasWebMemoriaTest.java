package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class ReservasWebMemoriaTest extends ReservasWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
