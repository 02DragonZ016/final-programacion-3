package vista;

import logica.AuthService;
import logica.ReservaService;
import modelo.EstadoReserva;
import modelo.Pasajero;
import modelo.Reserva;
import modelo.Vuelo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PanelMisReservas extends JPanel {

    private final AuthService authService;
    private final ReservaService reservaService;
    private final Runnable onCambioDatos;

    private JComboBox<String> cbFiltro;
    private JTable tablaReservas;
    private DefaultTableModel modeloTabla;
    private JTextArea txtDetalle;
    private List<Reserva> reservasMostradas = new ArrayList<>();

    public PanelMisReservas(AuthService authService, ReservaService reservaService, Runnable onCambioDatos) {
        this.authService = authService;
        this.reservaService = reservaService;
        this.onCambioDatos = onCambioDatos;
        construirUI();
        recargar();
    }

    private void construirUI() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.FONDO);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        // Barra superior de filtro
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.setBackground(UITheme.TARJETA);
        top.setBorder(UITheme.bordeTarjeta());

        JLabel lblFiltro = new JLabel("Mostrar:");
        lblFiltro.setFont(UITheme.FUENTE_NEGRITA);
        cbFiltro = new JComboBox<>(new String[]{"Reservas Actuales", "Reservas Pasadas / Canceladas"});
        JButton btnActualizar = UITheme.crearBotonSecundario("Actualizar");

        top.add(lblFiltro);
        top.add(cbFiltro);
        top.add(btnActualizar);
        add(top, BorderLayout.NORTH);

        // Tabla + Detalle dividido
        String[] cols = {"Código", "Vuelo", "Ruta", "Fecha Salida", "Pasajeros", "Total (ARS)", "Estado"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaReservas = new JTable(modeloTabla);
        UITheme.estilizarTabla(tablaReservas);
        tablaReservas.getColumnModel().getColumn(6).setCellRenderer(UITheme.crearRendererEstado());

        txtDetalle = new JTextArea(7, 40);
        txtDetalle.setEditable(false);
        txtDetalle.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtDetalle.setBorder(new EmptyBorder(8, 10, 8, 10));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tablaReservas), new JScrollPane(txtDetalle));
        split.setResizeWeight(0.65);
        add(split, BorderLayout.CENTER);

        // Botones de gestión
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setBackground(UITheme.FONDO);

        JButton btnCheckIn = UITheme.crearBotonPrimario("Check-in / Tarjeta de Embarque");
        JButton btnCambiar = UITheme.crearBotonSecundario("Cambiar Vuelo");
        JButton btnCancelar = UITheme.crearBotonPeligro("Cancelar Reserva");

        acciones.add(btnCambiar);
        acciones.add(btnCancelar);
        acciones.add(btnCheckIn);
        add(acciones, BorderLayout.SOUTH);

        cbFiltro.addActionListener(e -> recargar());
        btnActualizar.addActionListener(e -> recargar());
        tablaReservas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalleSeleccionado();
            }
        });

        btnCheckIn.addActionListener(e -> ejecutarCheckIn());
        btnCambiar.addActionListener(e -> ejecutarCambioVuelo());
        btnCancelar.addActionListener(e -> ejecutarCancelacion());
    }

    public void recargar() {
        boolean soloActuales = cbFiltro.getSelectedIndex() == 0;
        reservasMostradas = reservaService.obtenerReservasUsuario(authService.getUsuarioActual(), soloActuales);
        modeloTabla.setRowCount(0);
        for (Reserva r : reservasMostradas) {
            Vuelo v = r.getVuelo();
            modeloTabla.addRow(new Object[]{
                    r.getCodigoReserva(),
                    v.getCodigoVuelo() + " (" + v.getAerolinea() + ")",
                    v.getOrigen() + " -> " + v.getDestino(),
                    v.getHorarioFormateado(),
                    r.getPasajeros().size(),
                    String.format("$%,.2f", r.getMontoTotal()),
                    r.getEstado().getDescripcion()
            });
        }
        txtDetalle.setText("Seleccioná una reserva para ver los pasajeros, el estado del pago y las opciones disponibles.");
    }

    private Reserva getReservaSeleccionada() {
        int fila = tablaReservas.getSelectedRow();
        if (fila < 0 || fila >= reservasMostradas.size()) {
            return null;
        }
        return reservasMostradas.get(fila);
    }

    private void mostrarDetalleSeleccionado() {
        Reserva r = getReservaSeleccionada();
        if (r == null) {
            return;
        }
        Vuelo v = r.getVuelo();
        StringBuilder sb = new StringBuilder();
        sb.append("Reserva: ").append(r.getCodigoReserva())
          .append(" | Creada: ").append(r.getFechaReservaFormateada())
          .append(" | Estado Vuelo: ").append(v.getEstado()).append("\n");
        if (r.getPago() != null) {
            sb.append("Pago: ").append(r.getPago()).append("\n");
        }
        sb.append("Pasajeros:\n");
        for (Pasajero p : r.getPasajeros()) {
            sb.append("  - ").append(p.getNombreCompleto())
              .append(" | Pasaporte: ").append(p.getNumeroPasaporte())
              .append(" | Asiento: ").append(p.getAsientoAsignado()).append("\n");
        }
        txtDetalle.setText(sb.toString());
    }

    private void ejecutarCheckIn() {
        Reserva r = getReservaSeleccionada();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná una reserva primero.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            reservaService.realizarCheckIn(r);
            recargar();
            Window owner = SwingUtilities.getWindowAncestor(this);
            new DialogoTarjetaEmbarque(owner, r).setVisible(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo realizar Check-in", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ejecutarCambioVuelo() {
        Reserva r = getReservaSeleccionada();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná una reserva primero.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Vuelo> alternativos = reservaService.buscarVuelosAlternativosParaCambio(r);
        if (alternativos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay vuelos alternativos disponibles con asientos suficientes.",
                    "Sin disponibilidad", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Vuelo[] opciones = alternativos.toArray(new Vuelo[0]);
        Vuelo elegido = (Vuelo) JOptionPane.showInputDialog(
                this,
                "Seleccioná el nuevo vuelo para la reserva " + r.getCodigoReserva() + ":",
                "Cambiar Vuelo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (elegido != null) {
            try {
                reservaService.cambiarVueloReserva(r, elegido);
                JOptionPane.showMessageDialog(this,
                        "Vuelo actualizado a " + elegido.getCodigoVuelo() + ".\nSe envió confirmación por correo.",
                        "Cambio Exitoso", JOptionPane.INFORMATION_MESSAGE);
                recargar();
                if (onCambioDatos != null) onCambioDatos.run();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cambiar vuelo", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void ejecutarCancelacion() {
        Reserva r = getReservaSeleccionada();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná una reserva primero.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (r.getEstado() == EstadoReserva.CANCELADA) {
            JOptionPane.showMessageDialog(this, "Esta reserva ya está cancelada.", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        double reembolso = reservaService.calcularMontoReembolso(r);
        String politica = reservaService.obtenerPoliticaReembolsoTexto(r);

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("¿Confirmás cancelar la reserva %s?\n\nPolítica aplicable: %s\nMonto a reembolsar: $%,.2f ARS",
                        r.getCodigoReserva(), politica, reembolso),
                "Confirmar Cancelación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                double devuelto = reservaService.cancelarReserva(r);
                JOptionPane.showMessageDialog(this,
                        String.format("Reserva cancelada.\nReembolso procesado: $%,.2f ARS.", devuelto),
                        "Cancelación Completa", JOptionPane.INFORMATION_MESSAGE);
                recargar();
                if (onCambioDatos != null) onCambioDatos.run();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
