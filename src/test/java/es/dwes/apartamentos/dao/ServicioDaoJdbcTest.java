package es.dwes.apartamentos.dao;

/** El contrato de ServicioDao, probado con la implementación "jdbc". */
class ServicioDaoJdbcTest extends ServicioDaoContratoTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
