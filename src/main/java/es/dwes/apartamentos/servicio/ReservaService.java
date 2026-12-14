package es.dwes.apartamentos.servicio;

import es.dwes.apartamentos.dao.ApartamentoDao;
import es.dwes.apartamentos.dao.ReservaDao;
import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/** Las reglas de las reservas (UT3). No sabe si los datos están en memoria, JDBC o JPA, ni quién la llama. */
public class ReservaService {

    public static final int MIN_NOCHES = 1;
    public static final int MAX_NOCHES = 30;

    private final ApartamentoDao apartamentos;
    private final ReservaDao reservas;

    public ReservaService(ApartamentoDao apartamentos, ReservaDao reservas) {
        this.apartamentos = apartamentos;
        this.reservas = reservas;
    }

    /** Todas las reservas de todos los apartamentos, por fecha de entrada. */
    public List<ReservaDto> todas() {
        return reservas.todas().stream().map(Mapper::aDto).toList();
    }

    /** Las reservas del apartamento (confirmadas y canceladas), por fecha de entrada. */
    public List<ReservaDto> delApartamento(long apartamentoId) {
        apartamentos.buscar(apartamentoId).orElseThrow(() -> new NoEncontradoException("El apartamento no existe."));
        return reservas.delApartamento(apartamentoId).stream().map(Mapper::aDto).toList();
    }

    public ReservaDto buscar(long id) {
        return Mapper.aDto(reservas.buscar(id).orElseThrow(() -> new NoEncontradoException("La reserva no existe.")));
    }

    /**
     * Reserva un apartamento.
     *
     * @throws ReglaDeNegocioException si la salida no es posterior a la entrada, si las noches no van de 1 a 30,
     *         si hay más huéspedes que plazas, si el apartamento no existe o si ya está reservado esos días
     */
    public ReservaDto reservar(long apartamentoId, LocalDate entrada, LocalDate salida, int huespedes) {
        Apartamento apartamento = apartamentos.buscar(apartamentoId)
                .orElseThrow(() -> new ReglaDeNegocioException("El apartamento no existe."));
        validar(null, apartamento, entrada, salida, huespedes);
        return Mapper.aDto(reservas.guardar(new Reserva(apartamento, entrada, salida, huespedes)));
    }

    /**
     * Cambia las fechas y los huéspedes de una reserva confirmada (el apartamento no se cambia). Mismas reglas que
     * {@link #reservar}; la propia reserva no cuenta como solape consigo misma.
     *
     * @throws NoEncontradoException si no existe
     * @throws ReglaDeNegocioException si está cancelada o rompe alguna regla
     */
    public ReservaDto actualizar(long id, LocalDate entrada, LocalDate salida, int huespedes) {
        Reserva reserva = reservas.buscar(id).orElseThrow(() -> new NoEncontradoException("La reserva no existe."));
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new ReglaDeNegocioException("Solo se pueden modificar reservas confirmadas.");
        }
        validar(id, reserva.getApartamento(), entrada, salida, huespedes);
        reserva.setEntrada(entrada);
        reserva.setSalida(salida);
        reserva.setHuespedes(huespedes);
        return Mapper.aDto(reservas.actualizar(reserva));
    }

    /**
     * Borra una reserva que ya está cancelada.
     *
     * @throws NoEncontradoException si no existe
     * @throws ReglaDeNegocioException si sigue confirmada (primero se cancela)
     */
    public void borrar(long id) {
        Reserva reserva = reservas.buscar(id).orElseThrow(() -> new NoEncontradoException("La reserva no existe."));
        if (reserva.getEstado() == EstadoReserva.CONFIRMADA) {
            throw new ReglaDeNegocioException("Cancela la reserva antes de borrarla.");
        }
        reservas.borrar(id);
    }

    /**
     * Cancela una reserva.
     *
     * @throws NoEncontradoException si no existe
     * @throws ReglaDeNegocioException si ya estaba cancelada
     */
    public ReservaDto cancelar(long reservaId) {
        Reserva reserva = reservas.buscar(reservaId)
                .orElseThrow(() -> new NoEncontradoException("La reserva no existe."));
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new ReglaDeNegocioException("La reserva ya estaba cancelada.");
        }
        reservas.cancelar(reservaId);
        return Mapper.aDto(reservas.buscar(reservaId).orElseThrow());
    }

    /** Suma del importe de las reservas CONFIRMADAS del apartamento. */
    public BigDecimal ingresosDelApartamento(long apartamentoId) {
        apartamentos.buscar(apartamentoId).orElseThrow(() -> new NoEncontradoException("El apartamento no existe."));
        return reservas.delApartamento(apartamentoId).stream()
                .filter(r -> r.getEstado() == EstadoReserva.CONFIRMADA)
                .map(Reserva::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<DisponibleDto> disponibles(LocalDate entrada, LocalDate salida, int huespedes) {
        // TODO examen: escribe aquí este método (lee el enunciado) y borra la línea de abajo.
        throw new UnsupportedOperationException();
    }

    public ReservaDto reservarElMasBarato(LocalDate entrada, LocalDate salida, int huespedes) {
        // TODO examen: escribe aquí este método (lee el enunciado) y borra la línea de abajo.
        throw new UnsupportedOperationException();
    }

    /** Las reglas comunes de reservar y actualizar; {@code idPropio} es la reserva que se edita (null si es nueva). */
    private void validar(Long idPropio, Apartamento apartamento, LocalDate entrada, LocalDate salida, int huespedes) {
        if (!salida.isAfter(entrada)) {
            throw new ReglaDeNegocioException("La salida debe ser posterior a la entrada.");
        }
        long noches = ChronoUnit.DAYS.between(entrada, salida);
        if (noches < MIN_NOCHES || noches > MAX_NOCHES) {
            throw new ReglaDeNegocioException("Se reserva de " + MIN_NOCHES + " a " + MAX_NOCHES + " noches.");
        }
        if (huespedes < 1) {
            throw new ReglaDeNegocioException("Tiene que haber al menos 1 huésped.");
        }
        if (huespedes > apartamento.getPlazas()) {
            throw new ReglaDeNegocioException("El apartamento solo tiene " + apartamento.getPlazas() + " plazas.");
        }
        boolean ocupado = reservas.confirmadasQueSolapan(apartamento.getId(), entrada, salida).stream()
                .anyMatch(otra -> !otra.getId().equals(idPropio));
        if (ocupado) {
            throw new ReglaDeNegocioException("El apartamento ya está reservado en esas fechas.");
        }
    }
}
