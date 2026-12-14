package es.dwes.apartamentos.dao;

/** El contrato de ReservaDao, probado con la implementación "memoria". */
class ReservaDaoMemoriaTest extends ReservaDaoContratoTest {

    @Override
    String modo() {
        return "memoria";
    }
}
