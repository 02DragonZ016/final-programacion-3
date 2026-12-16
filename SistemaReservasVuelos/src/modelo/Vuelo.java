package modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Vuelo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String codigoVuelo;
    private String origen;
    private String destino;
    private LocalDate fechaSalida;
    private LocalTime horaSalida;
    private int duracionMinutos;
    private String aerolinea;
    private double precio;
    private int asientosTotales;
    private int asientosDisponibles;
    private EstadoVuelo estado;
    private String observacionEstado;
    private String puertaEmbarque;

    public Vuelo(String codigoVuelo, String origen, String destino, LocalDate fechaSalida,
                 LocalTime horaSalida, int duracionMinutos, String aerolinea, double precio,
                 int asientosTotales, String puertaEmbarque) {
        this.codigoVuelo = codigoVuelo;
        this.origen = origen;
        this.destino = destino;
        this.fechaSalida = fechaSalida;
        this.horaSalida = horaSalida;
        this.duracionMinutos = duracionMinutos;
        this.aerolinea = aerolinea;
        this.precio = precio;
        this.asientosTotales = asientosTotales;
        this.asientosDisponibles = asientosTotales;
        this.estado = EstadoVuelo.A_TIEMPO;
        this.observacionEstado = "Operando según programación";
        this.puertaEmbarque = puertaEmbarque;
    }

    public String getCodigoVuelo() {
        return codigoVuelo;
    }

    public void setCodigoVuelo(String codigoVuelo) {
        this.codigoVuelo = codigoVuelo;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDate fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public LocalDateTime getFechaHoraSalida() {
        return LocalDateTime.of(fechaSalida, horaSalida);
    }

    public LocalTime getHoraLlegadaEstimada() {
        return horaSalida.plusMinutes(duracionMinutos);
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public String getDuracionFormateada() {
        int horas = duracionMinutos / 60;
        int mins = duracionMinutos % 60;
        return String.format("%dh %02dm", horas, mins);
    }

    public String getAerolinea() {
        return aerolinea;
    }

    public void setAerolinea(String aerolinea) {
        this.aerolinea = aerolinea;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getAsientosTotales() {
        return asientosTotales;
    }

    public int getAsientosDisponibles() {
        return asientosDisponibles;
    }

    public void setAsientosDisponibles(int asientosDisponibles) {
        this.asientosDisponibles = Math.max(0, Math.min(asientosTotales, asientosDisponibles));
    }

    public EstadoVuelo getEstado() {
        return estado;
    }

    public void setEstado(EstadoVuelo estado) {
        this.estado = estado;
    }

    public String getObservacionEstado() {
        return observacionEstado;
    }

    public void setObservacionEstado(String observacionEstado) {
        this.observacionEstado = observacionEstado;
    }

    public String getPuertaEmbarque() {
        return puertaEmbarque;
    }

    public void setPuertaEmbarque(String puertaEmbarque) {
        this.puertaEmbarque = puertaEmbarque;
    }

    public String getHorarioFormateado() {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
        return fechaSalida.format(df) + " " + horaSalida.format(tf);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vuelo)) return false;
        Vuelo vuelo = (Vuelo) o;
        return Objects.equals(codigoVuelo, vuelo.codigoVuelo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoVuelo);
    }

    @Override
    public String toString() {
        return codigoVuelo + " | " + origen + " -> " + destino + " (" + getHorarioFormateado() + ")";
    }
}
