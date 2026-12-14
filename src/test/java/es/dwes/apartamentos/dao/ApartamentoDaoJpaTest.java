package es.dwes.apartamentos.dao;

/** El contrato de ApartamentoDao, probado con la implementación "jpa". */
class ApartamentoDaoJpaTest extends ApartamentoDaoContratoTest {

    @Override
    String modo() {
        return "jpa";
    }
}
