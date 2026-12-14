package es.dwes.apartamentos.dao;

/** El contrato de ApartamentoDao, probado con la implementación "jdbc". */
class ApartamentoDaoJdbcTest extends ApartamentoDaoContratoTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
