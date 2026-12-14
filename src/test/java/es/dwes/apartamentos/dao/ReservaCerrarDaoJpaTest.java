package es.dwes.apartamentos.dao;

/** El contrato de cerrar un apartamento, probado con la implementación "jpa". */
class ReservaCerrarDaoJpaTest extends ReservaCerrarContratoTest {

    @Override
    String modo() {
        return "jpa";
    }
}
