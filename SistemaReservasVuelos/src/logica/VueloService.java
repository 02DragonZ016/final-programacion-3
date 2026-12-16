package logica;

import modelo.EstadoReserva;
import modelo.EstadoVuelo;
import modelo.Reserva;
import modelo.Vuelo;
import persistencia.GestorPersistencia;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class VueloService {

    public enum CriterioOrden {
        PRECIO_ASC("Precio (menor a mayor)"),
        HORARIO_ASC("Horario de salida"),
        DURACION_ASC("Duración (menor a mayor)"),
        AEROLINEA_ASC("Aerolínea (A-Z)");

        private final String descripcion;

        CriterioOrden(String descripcion) {
            this.descripcion = descripcion;
        }

        @Override
        public String toString() {
            return descripcion;
        }
    }

    private final GestorPersistencia persistencia;
    private final NotificacionService notificacionService;

    public VueloService(GestorPersistencia persistencia, NotificacionService notificacionService) {
        this.persistencia = persistencia;
        this.notificacionService = notificacionService;
    }

    public List<Vuelo> buscarVuelos(String origen, String destino, LocalDate fecha,
                                    int cantidadPasajeros, CriterioOrden orden) {
        if (cantidadPasajeros < 1) {
            throw new IllegalArgumentException("La cantidad de pasajeros debe ser al menos 1.");
        }

        List<Vuelo> resultados = new ArrayList<>();
        String origNorm = origen != null ? origen.trim().toLowerCase() : "";
        String destNorm = destino != null ? destino.trim().toLowerCase() : "";

        for (Vuelo v : persistencia.getVuelos()) {
            // No mostrar vuelos pasados ni cancelados en la búsqueda de compra
            if (v.getFechaSalida().isBefore(LocalDate.now())) {
                continue;
            }
            if (v.getEstado() == EstadoVuelo.CANCELADO) {
                continue;
            }
            if (v.getAsientosDisponibles() < cantidadPasajeros) {
                continue;
            }
            if (!origNorm.isEmpty() && !origNorm.equals("todos")
                    && !v.getOrigen().toLowerCase().contains(origNorm)) {
                continue;
            }
            if (!destNorm.isEmpty() && !destNorm.equals("todos")
                    && !v.getDestino().toLowerCase().contains(destNorm)) {
                continue;
            }
            if (fecha != null && !v.getFechaSalida().equals(fecha)) {
                continue;
            }
            resultados.add(v);
        }

        Comparator<Vuelo> comparator;
        if (orden == null) {
            orden = CriterioOrden.PRECIO_ASC;
        }
        switch (orden) {
            case HORARIO_ASC:
                comparator = Comparator.comparing(Vuelo::getFechaHoraSalida);
                break;
            case DURACION_ASC:
                comparator = Comparator.comparingInt(Vuelo::getDuracionMinutos);
                break;
            case AEROLINEA_ASC:
                comparator = Comparator.comparing(Vuelo::getAerolinea, String.CASE_INSENSITIVE_ORDER);
                break;
            case PRECIO_ASC:
            default:
                comparator = Comparator.comparingDouble(Vuelo::getPrecio);
                break;
        }
        resultados.sort(comparator);
        return resultados;
    }

    public List<Vuelo> listarTodosLosVuelosVigentes() {
        List<Vuelo> lista = new ArrayList<>();
        for (Vuelo v : persistencia.getVuelos()) {
            if (!v.getFechaSalida().isBefore(LocalDate.now().minusDays(1))) {
                lista.add(v);
            }
        }
        lista.sort(Comparator.comparing(Vuelo::getFechaHoraSalida));
        return lista;
    }

    public List<String> obtenerOrigenesDisponibles() {
        Set<String> set = new TreeSet<>();
        for (Vuelo v : persistencia.getVuelos()) {
            set.add(v.getOrigen());
        }
        return new ArrayList<>(set);
    }

    public List<String> obtenerDestinosDisponibles() {
        Set<String> set = new TreeSet<>();
        for (Vuelo v : persistencia.getVuelos()) {
            set.add(v.getDestino());
        }
        return new ArrayList<>(set);
    }

    public int actualizarEstadoVuelo(String codigoVuelo, EstadoVuelo nuevoEstado, String observacion) {
        Vuelo vueloEncontrado = null;
        for (Vuelo v : persistencia.getVuelos()) {
            if (v.getCodigoVuelo().equalsIgnoreCase(codigoVuelo)) {
                vueloEncontrado = v;
                break;
            }
        }
        if (vueloEncontrado == null) {
            throw new IllegalArgumentException("No se encontró el vuelo " + codigoVuelo);
        }

        EstadoVuelo estadoAnterior = vueloEncontrado.getEstado();
        vueloEncontrado.setEstado(nuevoEstado);
        vueloEncontrado.setObservacionEstado(
                (observacion == null || observacion.trim().isEmpty())
                        ? nuevoEstado.getDescripcion()
                        : observacion.trim()
        );
        persistencia.guardarTodo();

        int notificados = 0;
        if (estadoAnterior != nuevoEstado || (observacion != null && !observacion.trim().isEmpty())) {
            for (Reserva r : persistencia.getReservas()) {
                if (r.getVuelo().getCodigoVuelo().equalsIgnoreCase(codigoVuelo)
                        && r.getEstado() != EstadoReserva.CANCELADA) {
                    notificacionService.enviarCorreo(
                            r.getUsuario().getCorreo(),
                            "Alerta de Vuelo " + vueloEncontrado.getCodigoVuelo() + " - " + nuevoEstado,
                            "Estimado/a " + r.getUsuario().getNombre() + ",\n\n"
                                    + "Le informamos una actualización importante en su vuelo "
                                    + vueloEncontrado.getCodigoVuelo() + " (" + vueloEncontrado.getOrigen()
                                    + " -> " + vueloEncontrado.getDestino() + "):\n"
                                    + "Nuevo estado: " + nuevoEstado.getDescripcion() + "\n"
                                    + "Detalle: " + vueloEncontrado.getObservacionEstado() + "\n"
                                    + "Código de reserva: " + r.getCodigoReserva() + "\n\n"
                                    + (nuevoEstado == EstadoVuelo.CANCELADO
                                    ? "Puede cancelar su reserva desde 'Mis Reservas' con reembolso del 100%."
                                    : "Por favor verifique la puerta de embarque (" + vueloEncontrado.getPuertaEmbarque() + ").")
                    );
                    notificados++;
                }
            }
        }
        return notificados;
    }
}
