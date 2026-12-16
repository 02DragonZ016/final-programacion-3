package modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Pago implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idTransaccion;
    private String codigoReserva;
    private double monto;
    private MetodoPago metodoPago;
    private String ultimos4Digitos;
    private String titular;
    private EstadoPago estado;
    private LocalDateTime fechaTransaccion;
    private double montoReembolsado;

    public Pago(String idTransaccion, String codigoReserva, double monto,
                MetodoPago metodoPago, String ultimos4Digitos, String titular) {
        this.idTransaccion = idTransaccion;
        this.codigoReserva = codigoReserva;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.ultimos4Digitos = ultimos4Digitos;
        this.titular = titular;
        this.estado = EstadoPago.PENDIENTE;
        this.fechaTransaccion = LocalDateTime.now();
        this.montoReembolsado = 0.0;
    }

    public String getIdTransaccion() {
        return idTransaccion;
    }

    public String getCodigoReserva() {
        return codigoReserva;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public String getUltimos4Digitos() {
        return ultimos4Digitos;
    }

    public String getTitular() {
        return titular;
    }

    public EstadoPago getEstado() {
        return estado;
    }

    public void setEstado(EstadoPago estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaTransaccion() {
        return fechaTransaccion;
    }

    public String getFechaFormateada() {
        return fechaTransaccion.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    public double getMontoReembolsado() {
        return montoReembolsado;
    }

    public void setMontoReembolsado(double montoReembolsado) {
        this.montoReembolsado = montoReembolsado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pago)) return false;
        Pago pago = (Pago) o;
        return Objects.equals(idTransaccion, pago.idTransaccion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTransaccion);
    }

    @Override
    public String toString() {
        return idTransaccion + " | " + metodoPago + " | $" + String.format("%.2f", monto) + " | " + estado;
    }
}
