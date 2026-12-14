package es.dwes.apartamentos.dao;

/** El contrato de cerrar un apartamento, probado con la implementación "jdbc". */
class ReservaCerrarDaoJdbcTest extends ReservaCerrarContratoTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
