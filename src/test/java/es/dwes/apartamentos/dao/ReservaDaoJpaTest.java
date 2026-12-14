package es.dwes.apartamentos.dao;

/** El contrato de ReservaDao, probado con la implementación "jpa". */
class ReservaDaoJpaTest extends ReservaDaoContratoTest {

    @Override
    String modo() {
        return "jpa";
    }
}
