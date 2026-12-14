package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class ServiciosTodosWebMemoriaTest extends ServiciosTodosWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
