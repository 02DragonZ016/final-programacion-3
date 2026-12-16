package logica;

import modelo.*;
import persistencia.GestorPersistencia;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class ReservaService {

    private final GestorPersistencia persistencia;
    private final NotificacionService notificacionService;

    public ReservaService(GestorPersistencia persistencia, NotificacionService notificacionService) {
        this.persistencia = persistencia;
        this.notificacionService = notificacionService;
    }

    public Reserva crearPreReserva(Usuario usuario, Vuelo vuelo, List<Pasajero> pasajeros) {
        if (usuario == null) {
            throw new IllegalStateException("Debe iniciar sesión para realizar una reserva.");
        }
        if (vuelo == null) {
            throw new IllegalArgumentException("Debe seleccionar un vuelo válido.");
        }
        if (vuelo.getEstado() == EstadoVuelo.CANCELADO) {
            throw new IllegalStateException("No es posible reservar un vuelo cancelado.");
        }
        if (pasajeros == null || pasajeros.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar al menos un pasajero.");
        }
        if (vuelo.getAsientosDisponibles() < pasajeros.size()) {
            throw new IllegalStateException("No hay suficientes asientos disponibles en el vuelo seleccionado.");
        }

        Set<String> pasaportesUnicos = new HashSet<>();
        for (Pasajero p : pasajeros) {
            if (p.getNombreCompleto() == null || p.getNombreCompleto().trim().length() < 3) {
                throw new IllegalArgumentException("Todos los pasajeros deben tener nombre completo válido.");
            }
            if (p.getFechaNacimiento() == null) {
                throw new IllegalArgumentException("Fecha de nacimiento inválida para " + p.getNombreCompleto());
            }
            if (!SeguridadUtil.esPasaporteValido(p.getNumeroPasaporte())) {
                throw new IllegalArgumentException("Número de pasaporte inválido para " + p.getNombreCompleto()
                        + " (6 a 12 caracteres alfanuméricos).");
            }
            if (!pasaportesUnicos.add(p.getNumeroPasaporte().toUpperCase())) {
                throw new IllegalArgumentException("Hay números de pasaporte duplicados en la misma reserva.");
            }
        }

        return new Reserva(
                SeguridadUtil.generarCodigoCorto("RES"),
                usuario,
                vuelo,
                pasajeros
        );
    }

    public List<Reserva> obtenerReservasUsuario(Usuario usuario, boolean soloActuales) {
        if (usuario == null) return Collections.emptyList();
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva r : persistencia.getReservas()) {
            if (r.getUsuario().getCorreo().equalsIgnoreCase(usuario.getCorreo())) {
                if (soloActuales && r.isReservaActual()) {
                    resultado.add(r);
                } else if (!soloActuales && !r.isReservaActual()) {
                    resultado.add(r);
                }
            }
        }
        resultado.sort(Comparator.comparing(Reserva::getFechaReserva).reversed());
        return resultado;
    }

    public double calcularMontoReembolso(Reserva reserva) {
        if (reserva == null || reserva.getEstado() == EstadoReserva.CANCELADA) {
            return 0.0;
        }
        if (reserva.getPago() == null || reserva.getPago().getEstado() != EstadoPago.APROBADO) {
            return 0.0;
        }
        // Si la aerolínea canceló el vuelo, corresponde 100% de reembolso
        if (reserva.getVuelo().getEstado() == EstadoVuelo.CANCELADO) {
            return reserva.getMontoTotal();
        }
        long horasRestantes = Duration.between(LocalDateTime.now(), reserva.getVuelo().getFechaHoraSalida()).toHours();
        if (horasRestantes >= 168) { // 7 días o más
            return reserva.getMontoTotal();
        } else if (horasRestantes >= 48) { // Entre 2 y 7 días
            return reserva.getMontoTotal() * 0.70;
        } else if (horasRestantes > 0) { // Menos de 48 horas
            return reserva.getMontoTotal() * 0.30;
        }
        return 0.0;
    }

    public String obtenerPoliticaReembolsoTexto(Reserva reserva) {
        if (reserva.getVuelo().getEstado() == EstadoVuelo.CANCELADO) {
            return "100% (Vuelo cancelado por la aerolínea)";
        }
        long horas = Duration.between(LocalDateTime.now(), reserva.getVuelo().getFechaHoraSalida()).toHours();
        if (horas >= 168) {
            return "100% (Cancelación con 7+ días de anticipación)";
        } else if (horas >= 48) {
            return "70% (Cancelación entre 48 hs y 7 días previos)";
        } else if (horas > 0) {
            return "30% (Cancelación con menos de 48 hs de anticipación)";
        }
        return "0% (El vuelo ya partió)";
    }

    public double cancelarReserva(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("Reserva inválida.");
        }
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalStateException("La reserva ya se encuentra cancelada.");
        }

        double reembolso = calcularMontoReembolso(reserva);
        reserva.setEstado(EstadoReserva.CANCELADA);

        // Liberar asientos en el vuelo
        Vuelo v = reserva.getVuelo();
        v.setAsientosDisponibles(v.getAsientosDisponibles() + reserva.getPasajeros().size());

        if (reserva.getPago() != null && reserva.getPago().getEstado() == EstadoPago.APROBADO) {
            reserva.getPago().setEstado(EstadoPago.REEMBOLSADO);
            reserva.getPago().setMontoReembolsado(reembolso);
        }

        persistencia.guardarTodo();

        notificacionService.enviarCorreo(
                reserva.getUsuario().getCorreo(),
                "Cancelación de Reserva " + reserva.getCodigoReserva(),
                "Hola " + reserva.getUsuario().getNombre() + ",\n\n"
                        + "Tu reserva " + reserva.getCodigoReserva() + " para el vuelo "
                        + v.getCodigoVuelo() + " (" + v.getOrigen() + " -> " + v.getDestino() + ") ha sido cancelada.\n"
                        + "Política aplicada: " + obtenerPoliticaReembolsoTexto(reserva) + "\n"
                        + "Monto reembolsado: $" + String.format("%,.2f", reembolso)
        );

        return reembolso;
    }

    public void cambiarVueloReserva(Reserva reserva, Vuelo nuevoVuelo) {
        if (reserva == null || nuevoVuelo == null) {
            throw new IllegalArgumentException("Datos inválidos para el cambio de vuelo.");
        }
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalStateException("No se puede modificar una reserva cancelada.");
        }
        if (reserva.getEstado() == EstadoReserva.CHECK_IN_REALIZADO) {
            throw new IllegalStateException("No se puede cambiar un vuelo después de realizar el check-in.");
        }
        if (nuevoVuelo.equals(reserva.getVuelo())) {
            throw new IllegalArgumentException("El nuevo vuelo debe ser diferente al actual.");
        }
        if (nuevoVuelo.getEstado() == EstadoVuelo.CANCELADO) {
            throw new IllegalStateException("El vuelo destino está cancelado.");
        }
        int cantPasajeros = reserva.getPasajeros().size();
        if (nuevoVuelo.getAsientosDisponibles() < cantPasajeros) {
            throw new IllegalStateException("El nuevo vuelo no cuenta con suficientes asientos disponibles.");
        }

        Vuelo vueloAnterior = reserva.getVuelo();
        vueloAnterior.setAsientosDisponibles(vueloAnterior.getAsientosDisponibles() + cantPasajeros);
        nuevoVuelo.setAsientosDisponibles(nuevoVuelo.getAsientosDisponibles() - cantPasajeros);

        reserva.setVuelo(nuevoVuelo);
        double nuevoMonto = nuevoVuelo.getPrecio() * cantPasajeros;
        reserva.setMontoTotal(nuevoMonto);

        persistencia.guardarTodo();

        notificacionService.enviarCorreo(
                reserva.getUsuario().getCorreo(),
                "Cambio de Vuelo Confirmado - " + reserva.getCodigoReserva(),
                "Hola " + reserva.getUsuario().getNombre() + ",\n\n"
                        + "Se ha actualizado tu reserva " + reserva.getCodigoReserva() + ".\n"
                        + "Vuelo anterior: " + vueloAnterior.getCodigoVuelo() + "\n"
                        + "Nuevo vuelo: " + nuevoVuelo.getCodigoVuelo() + " (" + nuevoVuelo.getOrigen()
                        + " -> " + nuevoVuelo.getDestino() + ", " + nuevoVuelo.getHorarioFormateado() + ")\n"
                        + "Nuevo total tarifario: $" + String.format("%,.2f", nuevoMonto)
        );
    }

    public void realizarCheckIn(Reserva reserva) {
        if (reserva == null) {
            throw new IllegalArgumentException("Reserva inválida.");
        }
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new IllegalStateException("No se puede hacer check-in en una reserva cancelada.");
        }
        if (reserva.getEstado() == EstadoReserva.PENDIENTE_PAGO) {
            throw new IllegalStateException("La reserva debe estar pagada y confirmada antes del check-in.");
        }
        if (reserva.getVuelo().getEstado() == EstadoVuelo.CANCELADO) {
            throw new IllegalStateException("El vuelo ha sido cancelado; no es posible realizar el check-in.");
        }
        if (reserva.getEstado() == EstadoReserva.CHECK_IN_REALIZADO) {
            return; // Ya realizado, se permite reimprimir tarjeta de embarque
        }

        // Asignar asientos consecutivos
        int filaBase = 10 + (Math.abs(reserva.getCodigoReserva().hashCode()) % 18);
        char[] letras = {'A', 'B', 'C', 'D', 'E', 'F'};
        int idx = 0;
        for (Pasajero p : reserva.getPasajeros()) {
            int fila = filaBase + (idx / letras.length);
            char letra = letras[idx % letras.length];
            p.setAsientoAsignado(fila + String.valueOf(letra));
            idx++;
        }

        reserva.setCodigoEmbarque("BP-" + reserva.getVuelo().getCodigoVuelo() + "-"
                + reserva.getCodigoReserva().replace("RES-", ""));
        reserva.setGrupoEmbarque("Grupo " + (char) ('A' + (filaBase % 3)));
        reserva.setEstado(EstadoReserva.CHECK_IN_REALIZADO);

        persistencia.guardarTodo();

        notificacionService.enviarCorreo(
                reserva.getUsuario().getCorreo(),
                "Check-in Completado y Tarjeta de Embarque - " + reserva.getCodigoReserva(),
                "Hola " + reserva.getUsuario().getNombre() + ",\n\n"
                        + "Tu check-in en línea para el vuelo " + reserva.getVuelo().getCodigoVuelo()
                        + " fue procesado.\nCódigo de embarque: " + reserva.getCodigoEmbarque()
                        + "\nPuerta: " + reserva.getVuelo().getPuertaEmbarque()
                        + "\nGrupo: " + reserva.getGrupoEmbarque()
        );
    }

    public List<Vuelo> buscarVuelosAlternativosParaCambio(Reserva reserva) {
        List<Vuelo> alternativos = new ArrayList<>();
        int cant = reserva.getPasajeros().size();
        for (Vuelo v : persistencia.getVuelos()) {
            if (!v.equals(reserva.getVuelo())
                    && v.getEstado() != EstadoVuelo.CANCELADO
                    && !v.getFechaHoraSalida().isBefore(LocalDateTime.now())
                    && v.getAsientosDisponibles() >= cant) {
                alternativos.add(v);
            }
        }
        alternativos.sort(Comparator.comparing(Vuelo::getFechaHoraSalida));
        return alternativos;
    }
}
