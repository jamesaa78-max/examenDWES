package es.dwes.apartamentos.servicio;

/** Se rompe una regla de la empresa (por ejemplo, el apartamento ya está reservado). El mensaje se puede mostrar. */
public class ReglaDeNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReglaDeNegocioException(String mensaje) {
        super(mensaje);
    }
}
