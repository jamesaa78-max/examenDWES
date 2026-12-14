package es.dwes.apartamentos.dao;

/** El contrato de ServicioDao, probado con la implementación "memoria". */
class ServicioDaoMemoriaTest extends ServicioDaoContratoTest {

    @Override
    String modo() {
        return "memoria";
    }
}
