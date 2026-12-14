package es.dwes.apartamentos.dao;

/** El contrato de ApartamentoDao, probado con la implementación "memoria". */
class ApartamentoDaoMemoriaTest extends ApartamentoDaoContratoTest {

    @Override
    String modo() {
        return "memoria";
    }
}
