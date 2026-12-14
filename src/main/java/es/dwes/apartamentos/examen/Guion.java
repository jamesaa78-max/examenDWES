package es.dwes.apartamentos.examen;

import es.dwes.apartamentos.dao.DaoFactory;
import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import es.dwes.apartamentos.modelo.Servicio;
import es.dwes.apartamentos.modelo.Trabajador;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Un guion de datos del examen: código Java que cambia los datos usando los DAO del proyecto. YA ESTÁ HECHO.
 * Aquí solo están las operaciones; los guiones de cada apartado (qué datos se cargan) llegan cifrados.
 */
public abstract class Guion {

    private DaoFactory fabrica;

    /** Aplica los cambios del guion con esos DAO. */
    public final void ejecutar(DaoFactory fabrica) {
        this.fabrica = fabrica;
        cambios();
    }

    /** Lo que hace cada guion. */
    protected abstract void cambios();

    /** Borra todo: servicios, reservas, trabajadores y apartamentos. */
    protected void vaciar() {
        fabrica.servicioDao().todos().forEach(s -> fabrica.servicioDao().borrar(s.getId()));
        fabrica.reservaDao().todas().forEach(r -> fabrica.reservaDao().borrar(r.getId()));
        fabrica.trabajadorDao().todos().forEach(t -> fabrica.trabajadorDao().borrar(t.getId()));
        fabrica.apartamentoDao().todos().forEach(a -> fabrica.apartamentoDao().borrar(a.getId()));
    }

    protected void apartamento(String nombre, String ciudad, int plazas, String precioNoche, boolean petFriendly) {
        fabrica.apartamentoDao().guardar(new Apartamento(nombre, ciudad, plazas, new BigDecimal(precioNoche), petFriendly));
    }

    protected void precio(String apartamento, String precioNoche) {
        Apartamento a = buscar(apartamento);
        a.setPrecioNoche(new BigDecimal(precioNoche));
        fabrica.apartamentoDao().actualizar(a);
    }

    /** Una reserva confirmada. Las fechas, como "2027-01-04". */
    protected void reserva(String apartamento, String entrada, String salida, int huespedes) {
        fabrica.reservaDao().guardar(new Reserva(buscar(apartamento), LocalDate.parse(entrada), LocalDate.parse(salida), huespedes));
    }

    /** Una reserva que ya está cancelada. */
    protected void reservaCancelada(String apartamento, String entrada, String salida, int huespedes) {
        reserva(apartamento, entrada, salida, huespedes);
        cancelar(apartamento, entrada);
    }

    /** Cancela la reserva de ese apartamento que entra ese día. */
    protected void cancelar(String apartamento, String entrada) {
        Reserva r = laQueEntra(apartamento, entrada);
        r.setEstado(EstadoReserva.CANCELADA);
        fabrica.reservaDao().actualizar(r);
    }

    /** Cambia las fechas de la reserva de ese apartamento que entra ese día. */
    protected void mover(String apartamento, String entrada, String nuevaEntrada, String nuevaSalida) {
        Reserva r = laQueEntra(apartamento, entrada);
        r.setEntrada(LocalDate.parse(nuevaEntrada));
        r.setSalida(LocalDate.parse(nuevaSalida));
        fabrica.reservaDao().actualizar(r);
    }

    /** Borra las reservas canceladas de ese apartamento. */
    protected void borrarCanceladas(String apartamento) {
        fabrica.reservaDao().delApartamento(buscar(apartamento).getId()).stream()
                .filter(r -> r.getEstado() == EstadoReserva.CANCELADA)
                .forEach(r -> fabrica.reservaDao().borrar(r.getId()));
    }

    protected void trabajador(String nombre, String apellidos, String dni, String direccion, String iban, String precioHora) {
        fabrica.trabajadorDao().guardar(new Trabajador(nombre, apellidos, dni, direccion, iban, new BigDecimal(precioHora)));
    }

    protected void servicio(String dni, String apartamento, String nombreServicio, int minutos) {
        Trabajador t = fabrica.trabajadorDao().buscarPorDni(dni).orElseThrow();
        fabrica.servicioDao().guardar(new Servicio(t, buscar(apartamento), nombreServicio, minutos));
    }

    private Apartamento buscar(String nombre) {
        return fabrica.apartamentoDao().buscarPorNombre(nombre)
                .orElseThrow(() -> new IllegalStateException("No existe el apartamento " + nombre));
    }

    private Reserva laQueEntra(String apartamento, String entrada) {
        LocalDate dia = LocalDate.parse(entrada);
        return fabrica.reservaDao().delApartamento(buscar(apartamento).getId()).stream()
                .filter(r -> r.getEntrada().equals(dia)).findFirst()
                .orElseThrow(() -> new IllegalStateException("No hay reserva de " + apartamento + " que entre el " + entrada));
    }
}
