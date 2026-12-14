package es.dwes.apartamentos.dao;

/** El contrato de ServicioDao, probado con la implementación "jpa". */
class ServicioDaoJpaTest extends ServicioDaoContratoTest {

    @Override
    String modo() {
        return "jpa";
    }
}
