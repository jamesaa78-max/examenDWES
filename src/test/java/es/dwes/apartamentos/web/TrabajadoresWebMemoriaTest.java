package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class TrabajadoresWebMemoriaTest extends TrabajadoresWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
