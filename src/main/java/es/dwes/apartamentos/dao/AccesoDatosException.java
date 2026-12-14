package es.dwes.apartamentos.dao;

/** Algo falló al hablar con la base de datos. No se puede arreglar desde el programa. */
public class AccesoDatosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
