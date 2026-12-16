package modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Reserva implements Serializable {
    private static final long serialVersionUID = 1L;

    private String codigoReserva;
    private Usuario usuario;
    private Vuelo vuelo;
    private List<Pasajero> pasajeros;
    private LocalDateTime fechaReserva;
    private EstadoReserva estado;
    private double montoTotal;
    private Pago pago;
    private String codigoEmbarque;
    private String grupoEmbarque;

    public Reserva(String codigoReserva, Usuario usuario, Vuelo vuelo, List<Pasajero> pasajeros) {
        this.codigoReserva = codigoReserva;
        this.usuario = usuario;
        this.vuelo = vuelo;
        this.pasajeros = pasajeros != null ? new ArrayList<>(pasajeros) : new ArrayList<>();
        this.fechaReserva = LocalDateTime.now();
        this.estado = EstadoReserva.PENDIENTE_PAGO;
        this.montoTotal = vuelo.getPrecio() * this.pasajeros.size();
        this.codigoEmbarque = null;
        this.grupoEmbarque = null;
    }

    public String getCodigoReserva() {
        return codigoReserva;
    }

    public void setCodigoReserva(String codigoReserva) {
        this.codigoReserva = codigoReserva;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Vuelo getVuelo() {
        return vuelo;
    }

    public void setVuelo(Vuelo vuelo) {
        this.vuelo = vuelo;
    }

    public List<Pasajero> getPasajeros() {
        return pasajeros;
    }

    public void setPasajeros(List<Pasajero> pasajeros) {
        this.pasajeros = pasajeros;
    }

    public LocalDateTime getFechaReserva() {
        return fechaReserva;
    }

    public String getFechaReservaFormateada() {
        return fechaReserva.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public Pago getPago() {
        return pago;
    }

    public void setPago(Pago pago) {
        this.pago = pago;
    }

    public String getCodigoEmbarque() {
        return codigoEmbarque;
    }

    public void setCodigoEmbarque(String codigoEmbarque) {
        this.codigoEmbarque = codigoEmbarque;
    }

    public String getGrupoEmbarque() {
        return grupoEmbarque;
    }

    public void setGrupoEmbarque(String grupoEmbarque) {
        this.grupoEmbarque = grupoEmbarque;
    }

    public boolean isReservaActual() {
        if (estado == EstadoReserva.CANCELADA) {
            return false;
        }
        return !vuelo.getFechaHoraSalida().isBefore(LocalDateTime.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reserva)) return false;
        Reserva reserva = (Reserva) o;
        return Objects.equals(codigoReserva, reserva.codigoReserva);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoReserva);
    }

    @Override
    public String toString() {
        return codigoReserva + " - " + vuelo.getCodigoVuelo() + " (" + estado + ")";
    }
}
