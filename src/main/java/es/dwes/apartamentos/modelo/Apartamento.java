package es.dwes.apartamentos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Un apartamento rural. Tiene muchas reservas y recibe muchos servicios (lado inverso de las relaciones). */
@Entity
@Table(name = "apartamento")
public class Apartamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String ciudad;

    @Column(nullable = false)
    private int plazas;

    @Column(name = "precio_noche", nullable = false, precision = 8, scale = 2)
    private BigDecimal precioNoche;

    @Column(name = "pet_friendly", nullable = false)
    private boolean petFriendly;

    @OneToMany(mappedBy = "apartamento")
    private List<Reserva> reservas = new ArrayList<>();

    @OneToMany(mappedBy = "apartamento")
    private List<Servicio> servicios = new ArrayList<>();

    /** Hibernate lo necesita para crear objetos al leer de la base de datos. */
    protected Apartamento() { }

    public Apartamento(String nombre, String ciudad, int plazas, BigDecimal precioNoche, boolean petFriendly) {
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.plazas = plazas;
        this.precioNoche = precioNoche;
        this.petFriendly = petFriendly;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCiudad() { return ciudad; }
    public int getPlazas() { return plazas; }
    public BigDecimal getPrecioNoche() { return precioNoche; }
    public boolean isPetFriendly() { return petFriendly; }
    public List<Reserva> getReservas() { return reservas; }
    public List<Servicio> getServicios() { return servicios; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public void setPlazas(int plazas) { this.plazas = plazas; }
    public void setPrecioNoche(BigDecimal precioNoche) { this.precioNoche = precioNoche; }
    public void setPetFriendly(boolean petFriendly) { this.petFriendly = petFriendly; }

    /** Solo lo usan los DAO que no son JPA (memoria y JDBC): con JPA lo pone la base de datos. */
    public void setId(Long id) { this.id = id; }

    @Override
    public String toString() {
        return "Apartamento{id=" + id + ", nombre='" + nombre + "'}";
    }
}
