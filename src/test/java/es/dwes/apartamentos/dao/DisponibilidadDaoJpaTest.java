package es.dwes.apartamentos.dao;

/** El contrato de la disponibilidad, probado con la implementación "jpa". */
class DisponibilidadDaoJpaTest extends DisponibilidadContratoTest {

    @Override
    String modo() {
        return "jpa";
    }
}
