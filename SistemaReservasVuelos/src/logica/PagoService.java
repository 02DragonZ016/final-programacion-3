package logica;

import modelo.*;
import persistencia.GestorPersistencia;

public class PagoService {

    private final GestorPersistencia persistencia;
    private final NotificacionService notificacionService;

    public PagoService(GestorPersistencia persistencia, NotificacionService notificacionService) {
        this.persistencia = persistencia;
        this.notificacionService = notificacionService;
    }

    public Pago procesarPago(Reserva reserva, MetodoPago metodo, String numeroTarjetaOCuenta,
                             String titular, String vencimiento, String cvv) {
        if (reserva == null) {
            throw new IllegalArgumentException("No hay una reserva activa para procesar el pago.");
        }
        if (titular == null || titular.trim().length() < 3) {
            throw new IllegalArgumentException("Ingresá el nombre del titular del medio de pago.");
        }

        String ultimos4;
        if (metodo == MetodoPago.TARJETA_CREDITO || metodo == MetodoPago.TARJETA_DEBITO) {
            if (!SeguridadUtil.esTarjetaValida(numeroTarjetaOCuenta)) {
                throw new IllegalArgumentException("El número de tarjeta ingresado no es válido (verificá los dígitos).");
            }
            if (!SeguridadUtil.esVencimientoValido(vencimiento)) {
                throw new IllegalArgumentException("La fecha de vencimiento (MM/AA) está vencida o es inválida.");
            }
            if (!SeguridadUtil.esCvvValido(cvv)) {
                throw new IllegalArgumentException("El código de seguridad (CVV) debe tener 3 o 4 dígitos.");
            }
            String limpio = numeroTarjetaOCuenta.replaceAll("[\\s-]", "");
            ultimos4 = limpio.substring(limpio.length() - 4);
        } else {
            // Transferencia bancaria
            if (numeroTarjetaOCuenta == null || numeroTarjetaOCuenta.trim().length() < 8) {
                throw new IllegalArgumentException("Ingresá un CBU / Alias o número de cuenta válido (mín. 8 caracteres).");
            }
            String limpio = numeroTarjetaOCuenta.trim();
            ultimos4 = limpio.substring(Math.max(0, limpio.length() - 4));
        }

        Vuelo vuelo = reserva.getVuelo();
        int cantPasajeros = reserva.getPasajeros().size();
        if (vuelo.getAsientosDisponibles() < cantPasajeros) {
            throw new IllegalStateException("Los asientos disponibles cambiaron y ya no alcanzan para esta reserva.");
        }

        Pago pago = new Pago(
                SeguridadUtil.generarCodigoCorto("TXN"),
                reserva.getCodigoReserva(),
                reserva.getMontoTotal(),
                metodo,
                ultimos4,
                titular.trim()
        );
        pago.setEstado(EstadoPago.APROBADO);

        reserva.setPago(pago);
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        vuelo.setAsientosDisponibles(vuelo.getAsientosDisponibles() - cantPasajeros);

        persistencia.getPagos().add(pago);
        persistencia.getReservas().add(reserva);
        persistencia.guardarTodo();

        StringBuilder recibo = new StringBuilder();
        recibo.append("Estimado/a ").append(reserva.getUsuario().getNombre()).append(",\n\n");
        recibo.append("¡Tu compra ha sido confirmada!\n\n");
        recibo.append("=== RECIBO DE COMPRA ===\n");
        recibo.append("Transacción: ").append(pago.getIdTransaccion()).append("\n");
        recibo.append("Fecha: ").append(pago.getFechaFormateada()).append("\n");
        recibo.append("Código de Reserva: ").append(reserva.getCodigoReserva()).append("\n");
        recibo.append("Método de Pago: ").append(pago.getMetodoPago())
              .append(" (**** ").append(pago.getUltimos4Digitos()).append(")\n");
        recibo.append("Total Pagado: $").append(String.format("%,.2f", pago.getMonto())).append("\n\n");
        recibo.append("=== DETALLES DEL VUELO ===\n");
        recibo.append("Vuelo: ").append(vuelo.getCodigoVuelo()).append(" - ").append(vuelo.getAerolinea()).append("\n");
        recibo.append("Ruta: ").append(vuelo.getOrigen()).append(" -> ").append(vuelo.getDestino()).append("\n");
        recibo.append("Salida: ").append(vuelo.getHorarioFormateado())
              .append(" (Duración: ").append(vuelo.getDuracionFormateada()).append(")\n");
        recibo.append("Pasajeros:\n");
        for (Pasajero p : reserva.getPasajeros()) {
            recibo.append("  - ").append(p.getNombreCompleto())
                  .append(" | Pasaporte: ").append(p.getNumeroPasaporte()).append("\n");
        }

        notificacionService.enviarCorreo(
                reserva.getUsuario().getCorreo(),
                "Confirmación de Compra y Recibo - Reserva " + reserva.getCodigoReserva(),
                recibo.toString()
        );

        return pago;
    }
}
