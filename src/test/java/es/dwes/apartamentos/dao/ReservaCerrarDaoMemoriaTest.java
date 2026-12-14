package es.dwes.apartamentos.dao;

/** El contrato de cerrar un apartamento, probado con la implementación "memoria". */
class ReservaCerrarDaoMemoriaTest extends ReservaCerrarContratoTest {

    @Override
    String modo() {
        return "memoria";
    }
}
