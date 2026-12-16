package vista;

import logica.VueloService;
import modelo.EstadoVuelo;
import modelo.Vuelo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PanelEstadoVuelos extends JPanel {

    private final VueloService vueloService;
    private final Runnable onEstadoActualizado;

    private JTable tablaEstados;
    private DefaultTableModel modeloTabla;
    private List<Vuelo> vuelosLista = new ArrayList<>();

    private JComboBox<EstadoVuelo> cbNuevoEstado;
    private JTextField txtObservacion;

    public PanelEstadoVuelos(VueloService vueloService, Runnable onEstadoActualizado) {
        this.vueloService = vueloService;
        this.onEstadoActualizado = onEstadoActualizado;
        construirUI();
        recargar();
    }

    private void construirUI() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.FONDO);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.FONDO);
        JLabel lblTitulo = new JLabel("Tablero de Horarios y Estado de Vuelos en Tiempo Real");
        lblTitulo.setFont(UITheme.FUENTE_SUBTITULO);
        lblTitulo.setForeground(UITheme.PRIMARIO);

        JButton btnRefrescar = UITheme.crearBotonSecundario("Refrescar Tablero");
        btnRefrescar.addActionListener(e -> recargar());

        top.add(lblTitulo, BorderLayout.WEST);
        top.add(btnRefrescar, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        String[] cols = {"Vuelo", "Aerolínea", "Origen", "Destino", "Salida", "Llegada Est.", "Puerta", "Estado", "Observación"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaEstados = new JTable(modeloTabla);
        UITheme.estilizarTabla(tablaEstados);
        tablaEstados.getColumnModel().getColumn(7).setCellRenderer(UITheme.crearRendererEstado());

        add(new JScrollPane(tablaEstados), BorderLayout.CENTER);

        // Panel de simulación de cambios de estado para notificar a pasajeros
        JPanel panelOperador = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelOperador.setBackground(UITheme.TARJETA);
        panelOperador.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UITheme.BORDE),
                "Actualizar Estado de Vuelo (Dispara notificaciones automáticas a pasajeros con reserva)"));

        cbNuevoEstado = new JComboBox<>(EstadoVuelo.values());
        txtObservacion = new JTextField(22);
        txtObservacion.setToolTipText("Ej: Demora por condiciones climáticas");
        JButton btnAplicar = UITheme.crearBotonPrimario("Aplicar Cambio y Notificar");

        panelOperador.add(new JLabel("Nuevo estado:"));
        panelOperador.add(cbNuevoEstado);
        panelOperador.add(new JLabel("Observación:"));
        panelOperador.add(txtObservacion);
        panelOperador.add(btnAplicar);

        btnAplicar.addActionListener(e -> aplicarCambioEstado());

        add(panelOperador, BorderLayout.SOUTH);
    }

    public void recargar() {
        vuelosLista = vueloService.listarTodosLosVuelosVigentes();
        modeloTabla.setRowCount(0);
        for (Vuelo v : vuelosLista) {
            modeloTabla.addRow(new Object[]{
                    v.getCodigoVuelo(),
                    v.getAerolinea(),
                    v.getOrigen(),
                    v.getDestino(),
                    v.getHorarioFormateado(),
                    v.getHoraLlegadaEstimada().toString(),
                    v.getPuertaEmbarque(),
                    v.getEstado().getDescripcion(),
                    v.getObservacionEstado()
            });
        }
    }

    private void aplicarCambioEstado() {
        int fila = tablaEstados.getSelectedRow();
        if (fila < 0 || fila >= vuelosLista.size()) {
            JOptionPane.showMessageDialog(this, "Seleccioná un vuelo de la tabla para actualizar su estado.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Vuelo seleccionado = vuelosLista.get(fila);
        EstadoVuelo nuevoEstado = (EstadoVuelo) cbNuevoEstado.getSelectedItem();
        String obs = txtObservacion.getText();

        int notificados = vueloService.actualizarEstadoVuelo(seleccionado.getCodigoVuelo(), nuevoEstado, obs);
        recargar();
        if (onEstadoActualizado != null) {
            onEstadoActualizado.run();
        }
        JOptionPane.showMessageDialog(this,
                "Estado del vuelo " + seleccionado.getCodigoVuelo() + " actualizado a: " + nuevoEstado + ".\n"
                        + "Notificaciones enviadas a pasajeros afectados: " + notificados,
                "Estado Actualizado", JOptionPane.INFORMATION_MESSAGE);
    }
}
