package es.dwes.apartamentos.dao;

/** El contrato de TrabajadorDao, probado con la implementación "memoria". */
class TrabajadorDaoMemoriaTest extends TrabajadorDaoContratoTest {

    @Override
    String modo() {
        return "memoria";
    }
}
