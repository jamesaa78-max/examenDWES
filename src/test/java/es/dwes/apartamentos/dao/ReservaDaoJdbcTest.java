package es.dwes.apartamentos.dao;

/** El contrato de ReservaDao, probado con la implementación "jdbc". */
class ReservaDaoJdbcTest extends ReservaDaoContratoTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
