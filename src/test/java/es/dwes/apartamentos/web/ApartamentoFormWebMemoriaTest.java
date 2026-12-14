package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class ApartamentoFormWebMemoriaTest extends ApartamentoFormWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
