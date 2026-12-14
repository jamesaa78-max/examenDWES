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

/** Un trabajador externo al que la empresa paga por el tiempo que dedica a cada servicio. */
@Entity
@Table(name = "trabajador")
public class Trabajador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Column(nullable = false, unique = true, length = 9)
    private String dni;

    @Column(nullable = false, length = 120)
    private String direccion;

    @Column(name = "iban_cuenta", nullable = false, length = 34)
    private String ibanCuenta;

    @Column(name = "precio_hora", nullable = false, precision = 6, scale = 2)
    private BigDecimal precioHora;

    @OneToMany(mappedBy = "trabajador")
    private List<Servicio> servicios = new ArrayList<>();

    /** Hibernate lo necesita para crear objetos al leer de la base de datos. */
    protected Trabajador() { }

    public Trabajador(String nombre, String apellidos, String dni, String direccion,
                      String ibanCuenta, BigDecimal precioHora) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dni = dni;
        this.direccion = direccion;
        this.ibanCuenta = ibanCuenta;
        this.precioHora = precioHora;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getDni() { return dni; }
    public String getDireccion() { return direccion; }
    public String getIbanCuenta() { return ibanCuenta; }
    public BigDecimal getPrecioHora() { return precioHora; }
    public List<Servicio> getServicios() { return servicios; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public void setDni(String dni) { this.dni = dni; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public void setIbanCuenta(String ibanCuenta) { this.ibanCuenta = ibanCuenta; }
    public void setPrecioHora(BigDecimal precioHora) { this.precioHora = precioHora; }

    /** Solo lo usan los DAO que no son JPA (memoria y JDBC): con JPA lo pone la base de datos. */
    public void setId(Long id) { this.id = id; }

    /** «Nombre Apellidos». */
    public String nombreCompleto() {
        return nombre + " " + apellidos;
    }

    @Override
    public String toString() {
        return "Trabajador{id=" + id + ", dni='" + dni + "'}";
    }
}
