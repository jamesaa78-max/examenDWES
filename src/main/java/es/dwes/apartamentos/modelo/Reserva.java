package es.dwes.apartamentos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Una reserva de un apartamento: de qué día a qué día (la salida no cuenta como noche) y cuánta gente. */
@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartamento_id", nullable = false)
    private Apartamento apartamento;

    @Column(nullable = false)
    private LocalDate entrada;

    @Column(nullable = false)
    private LocalDate salida;

    @Column(nullable = false)
    private int huespedes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReserva estado = EstadoReserva.CONFIRMADA;

    /** Hibernate lo necesita para crear objetos al leer de la base de datos. */
    protected Reserva() { }

    public Reserva(Apartamento apartamento, LocalDate entrada, LocalDate salida, int huespedes) {
        this.apartamento = apartamento;
        this.entrada = entrada;
        this.salida = salida;
        this.huespedes = huespedes;
    }

    public Long getId() { return id; }
    public Apartamento getApartamento() { return apartamento; }
    public LocalDate getEntrada() { return entrada; }
    public LocalDate getSalida() { return salida; }
    public int getHuespedes() { return huespedes; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
    public void setEntrada(LocalDate entrada) { this.entrada = entrada; }
    public void setSalida(LocalDate salida) { this.salida = salida; }
    public void setHuespedes(int huespedes) { this.huespedes = huespedes; }

    /** Solo lo usan los DAO que no son JPA (memoria y JDBC): con JPA lo pone la base de datos. */
    public void setId(Long id) { this.id = id; }

    /** Número de noches (de la entrada a la salida). */
    public long noches() {
        return ChronoUnit.DAYS.between(entrada, salida);
    }

    /** Noches por el precio por noche del apartamento. */
    public BigDecimal importe() {
        return apartamento.getPrecioNoche().multiply(BigDecimal.valueOf(noches()));
    }

    /** ¿Se pisa con [entrada, salida)? Una reserva que sale el día que otra entra no se pisa. */
    public boolean solapaCon(LocalDate otraEntrada, LocalDate otraSalida) {
        return entrada.isBefore(otraSalida) && otraEntrada.isBefore(salida);
    }

    @Override
    public String toString() {
        return "Reserva{id=" + id + ", " + entrada + " a " + salida + ", " + estado + "}";
    }
}
