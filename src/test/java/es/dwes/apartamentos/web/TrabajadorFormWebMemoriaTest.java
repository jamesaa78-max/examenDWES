package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class TrabajadorFormWebMemoriaTest extends TrabajadorFormWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
