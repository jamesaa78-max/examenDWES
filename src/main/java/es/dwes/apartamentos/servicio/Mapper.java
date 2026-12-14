package es.dwes.apartamentos.servicio;

import es.dwes.apartamentos.modelo.Apartamento;
import es.dwes.apartamentos.modelo.Reserva;
import es.dwes.apartamentos.modelo.Servicio;
import es.dwes.apartamentos.modelo.Trabajador;

/** Convierte entidades en DTO (UT3). Los cálculos (noches, importe, coste) viven en la entidad. */
public final class Mapper {

    private Mapper() { }

    public static ApartamentoDto aDto(Apartamento a) {
        return new ApartamentoDto(a.getId(), a.getNombre(), a.getCiudad(), a.getPlazas(),
                a.getPrecioNoche(), a.isPetFriendly());
    }

    public static ReservaDto aDto(Reserva r) {
        return new ReservaDto(r.getId(), r.getApartamento().getId(), r.getApartamento().getNombre(),
                r.getEntrada(), r.getSalida(), r.getHuespedes(), r.noches(), r.getEstado().name(), r.importe());
    }

    public static TrabajadorDto aDto(Trabajador t) {
        return new TrabajadorDto(t.getId(), t.getNombre(), t.getApellidos(), t.getDni(), t.getDireccion(),
                t.getPrecioHora());
    }

    public static ServicioDto aDto(Servicio s) {
        return new ServicioDto(s.getId(), s.getTrabajador().getId(), s.getTrabajador().nombreCompleto(),
                s.getApartamento().getId(), s.getApartamento().getNombre(),
                s.getNombreServicio(), s.getMinutos(), s.coste());
    }
}
