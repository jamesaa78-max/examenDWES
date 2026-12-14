package es.dwes.apartamentos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Un servicio hecho por un trabajador en un apartamento (entrega de llaves, lavandería, limpieza...). */
@Entity
@Table(name = "servicio")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajador_id", nullable = false)
    private Trabajador trabajador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartamento_id", nullable = false)
    private Apartamento apartamento;

    @Column(name = "nombre_servicio", nullable = false, length = 80)
    private String nombreServicio;

    /** Tiempo dedicado, en minutos. */
    @Column(nullable = false)
    private int minutos;

    /** Hibernate lo necesita para crear objetos al leer de la base de datos. */
    protected Servicio() { }

    public Servicio(Trabajador trabajador, Apartamento apartamento, String nombreServicio, int minutos) {
        this.trabajador = trabajador;
        this.apartamento = apartamento;
        this.nombreServicio = nombreServicio;
        this.minutos = minutos;
    }

    public Long getId() { return id; }
    public Trabajador getTrabajador() { return trabajador; }
    public Apartamento getApartamento() { return apartamento; }
    public String getNombreServicio() { return nombreServicio; }
    public int getMinutos() { return minutos; }

    public void setTrabajador(Trabajador trabajador) { this.trabajador = trabajador; }
    public void setApartamento(Apartamento apartamento) { this.apartamento = apartamento; }
    public void setNombreServicio(String nombreServicio) { this.nombreServicio = nombreServicio; }
    public void setMinutos(int minutos) { this.minutos = minutos; }

    /** Solo lo usan los DAO que no son JPA (memoria y JDBC): con JPA lo pone la base de datos. */
    public void setId(Long id) { this.id = id; }

    /** minutos / 60 por el precio por hora del trabajador, con 2 decimales (HALF_UP). */
    public BigDecimal coste() {
        return trabajador.getPrecioHora().multiply(BigDecimal.valueOf(minutos))
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return "Servicio{id=" + id + ", '" + nombreServicio + "', " + minutos + " min}";
    }
}
