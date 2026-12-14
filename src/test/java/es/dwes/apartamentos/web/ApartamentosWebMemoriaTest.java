package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class ApartamentosWebMemoriaTest extends ApartamentosWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
