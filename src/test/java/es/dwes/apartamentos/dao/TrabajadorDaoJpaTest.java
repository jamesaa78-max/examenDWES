package es.dwes.apartamentos.dao;

/** El contrato de TrabajadorDao, probado con la implementación "jpa". */
class TrabajadorDaoJpaTest extends TrabajadorDaoContratoTest {

    @Override
    String modo() {
        return "jpa";
    }
}
