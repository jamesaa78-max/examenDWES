package es.dwes.apartamentos.dao;

/** El contrato de TrabajadorDao, probado con la implementación "jdbc". */
class TrabajadorDaoJdbcTest extends TrabajadorDaoContratoTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
