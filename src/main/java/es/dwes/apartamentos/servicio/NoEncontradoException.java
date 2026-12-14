package es.dwes.apartamentos.servicio;

/** Lo que se pide no existe (un apartamento, una reserva, un trabajador...). En la web, un 404. */
public class NoEncontradoException extends ReglaDeNegocioException {

    private static final long serialVersionUID = 1L;

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
