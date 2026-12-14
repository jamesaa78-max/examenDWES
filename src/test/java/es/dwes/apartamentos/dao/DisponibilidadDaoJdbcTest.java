package es.dwes.apartamentos.dao;

/** El contrato de la disponibilidad, probado con la implementación "jdbc". */
class DisponibilidadDaoJdbcTest extends DisponibilidadContratoTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
