package es.dwes.apartamentos.dao;

/** El contrato de la disponibilidad, probado con la implementación "memoria". */
class DisponibilidadDaoMemoriaTest extends DisponibilidadContratoTest {

    @Override
    String modo() {
        return "memoria";
    }
}
