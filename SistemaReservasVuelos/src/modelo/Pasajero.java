package modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Pasajero implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String nombreCompleto;
    private LocalDate fechaNacimiento;
    private String numeroPasaporte;
    private String nacionalidad;
    private String asientoAsignado;

    public Pasajero(String id, String nombreCompleto, LocalDate fechaNacimiento,
                    String numeroPasaporte, String nacionalidad) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.fechaNacimiento = fechaNacimiento;
        this.numeroPasaporte = numeroPasaporte != null ? numeroPasaporte.trim().toUpperCase() : "";
        this.nacionalidad = nacionalidad;
        this.asientoAsignado = "Sin asignar";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getFechaNacimientoFormateada() {
        return fechaNacimiento != null
                ? fechaNacimiento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "";
    }

    public String getNumeroPasaporte() {
        return numeroPasaporte;
    }

    public void setNumeroPasaporte(String numeroPasaporte) {
        this.numeroPasaporte = numeroPasaporte != null ? numeroPasaporte.trim().toUpperCase() : "";
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public String getAsientoAsignado() {
        return asientoAsignado;
    }

    public void setAsientoAsignado(String asientoAsignado) {
        this.asientoAsignado = asientoAsignado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pasajero)) return false;
        Pasajero pasajero = (Pasajero) o;
        return Objects.equals(numeroPasaporte, pasajero.numeroPasaporte);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numeroPasaporte);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (Pasaporte: " + numeroPasaporte + ", Asiento: " + asientoAsignado + ")";
    }
}
