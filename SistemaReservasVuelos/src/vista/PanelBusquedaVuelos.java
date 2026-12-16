package vista;

import logica.*;
import modelo.Vuelo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class PanelBusquedaVuelos extends JPanel {

    private final AuthService authService;
    private final VueloService vueloService;
    private final ReservaService reservaService;
    private final PagoService pagoService;
    private final Runnable onReservaCompletada;

    private JComboBox<String> cbOrigen;
    private JComboBox<String> cbDestino;
    private JTextField txtFecha;
    private JSpinner spPasajeros;
    private JComboBox<VueloService.CriterioOrden> cbOrden;
    private JTable tablaVuelos;
    private DefaultTableModel modeloTabla;
    private List<Vuelo> vuelosMostrados = new ArrayList<>();

    public PanelBusquedaVuelos(AuthService authService, VueloService vueloService,
                               ReservaService reservaService, PagoService pagoService,
                               Runnable onReservaCompletada) {
        this.authService = authService;
        this.vueloService = vueloService;
        this.reservaService = reservaService;
        this.pagoService = pagoService;
        this.onReservaCompletada = onReservaCompletada;
        construirUI();
        ejecutarBusqueda();
    }

    private void construirUI() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.FONDO);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        // Panel de filtros
        JPanel panelFiltros = new JPanel(new GridBagLayout());
        panelFiltros.setBackground(UITheme.TARJETA);
        panelFiltros.setBorder(UITheme.bordeTarjeta());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbOrigen = new JComboBox<>();
        cbDestino = new JComboBox<>();
        cargarCombosCiudades();

        txtFecha = new JTextField(10);
        txtFecha.setToolTipText("Opcional: dd/MM/yyyy");
        spPasajeros = new JSpinner(new SpinnerNumberModel(1, 1, 9, 1));
        cbOrden = new JComboBox<>(VueloService.CriterioOrden.values());

        JButton btnBuscar = UITheme.crearBotonPrimario("Buscar Vuelos");
        JButton btnLimpiar = UITheme.crearBotonSecundario("Ver Todos");

        gbc.gridy = 0;
        gbc.gridx = 0; panelFiltros.add(new JLabel("Origen:"), gbc);
        gbc.gridx = 1; panelFiltros.add(cbOrigen, gbc);
        gbc.gridx = 2; panelFiltros.add(new JLabel("Destino:"), gbc);
        gbc.gridx = 3; panelFiltros.add(cbDestino, gbc);
        gbc.gridx = 4; panelFiltros.add(new JLabel("Fecha (dd/MM/yyyy):"), gbc);
        gbc.gridx = 5; panelFiltros.add(txtFecha, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; panelFiltros.add(new JLabel("Pasajeros:"), gbc);
        gbc.gridx = 1; panelFiltros.add(spPasajeros, gbc);
        gbc.gridx = 2; panelFiltros.add(new JLabel("Ordenar por:"), gbc);
        gbc.gridx = 3; panelFiltros.add(cbOrden, gbc);
        gbc.gridx = 4; panelFiltros.add(btnBuscar, gbc);
        gbc.gridx = 5; panelFiltros.add(btnLimpiar, gbc);

        add(panelFiltros, BorderLayout.NORTH);

        // Tabla de resultados
        String[] columnas = {"Código", "Aerolínea", "Origen", "Destino", "Fecha y Hora",
                "Duración", "Disponibles", "Precio (ARS)", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaVuelos = new JTable(modeloTabla);
        UITheme.estilizarTabla(tablaVuelos);
        tablaVuelos.getColumnModel().getColumn(8).setCellRenderer(UITheme.crearRendererEstado());

        JScrollPane scroll = new JScrollPane(tablaVuelos);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDE));
        add(scroll, BorderLayout.CENTER);

        // Barra inferior de acción
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.FONDO);
        JLabel lblAyuda = new JLabel("Seleccioná un vuelo de la lista para cargar los pasajeros y continuar con la reserva.");
        lblAyuda.setFont(UITheme.FUENTE_NORMAL);
        lblAyuda.setForeground(UITheme.TEXTO_SUAVE);

        JButton btnReservar = UITheme.crearBotonPrimario("Reservar Vuelo Seleccionado");
        footer.add(lblAyuda, BorderLayout.WEST);
        footer.add(btnReservar, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> ejecutarBusqueda());
        btnLimpiar.addActionListener(e -> {
            cbOrigen.setSelectedIndex(0);
            cbDestino.setSelectedIndex(0);
            txtFecha.setText("");
            spPasajeros.setValue(1);
            ejecutarBusqueda();
        });
        btnReservar.addActionListener(e -> iniciarReserva());
    }

    public void cargarCombosCiudades() {
        cbOrigen.removeAllItems();
        cbOrigen.addItem("Todos");
        for (String o : vueloService.obtenerOrigenesDisponibles()) {
            cbOrigen.addItem(o);
        }

        cbDestino.removeAllItems();
        cbDestino.addItem("Todos");
        for (String d : vueloService.obtenerDestinosDisponibles()) {
            cbDestino.addItem(d);
        }
    }

    public void ejecutarBusqueda() {
        LocalDate fecha = null;
        String fechaTexto = txtFecha.getText().trim();
        if (!fechaTexto.isEmpty()) {
            try {
                fecha = LocalDate.parse(fechaTexto, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Formato de fecha inválido. Usá dd/MM/yyyy (ej: 25/12/2026) o dejalo vacío.",
                        "Fecha inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String origen = (String) cbOrigen.getSelectedItem();
        String destino = (String) cbDestino.getSelectedItem();
        int cantPasajeros = (Integer) spPasajeros.getValue();
        VueloService.CriterioOrden orden = (VueloService.CriterioOrden) cbOrden.getSelectedItem();

        vuelosMostrados = vueloService.buscarVuelos(origen, destino, fecha, cantPasajeros, orden);
        modeloTabla.setRowCount(0);
        for (Vuelo v : vuelosMostrados) {
            modeloTabla.addRow(new Object[]{
                    v.getCodigoVuelo(),
                    v.getAerolinea(),
                    v.getOrigen(),
                    v.getDestino(),
                    v.getHorarioFormateado(),
                    v.getDuracionFormateada(),
                    v.getAsientosDisponibles(),
                    String.format("$%,.2f", v.getPrecio()),
                    v.getEstado().getDescripcion()
            });
        }
    }

    private void iniciarReserva() {
        int fila = tablaVuelos.getSelectedRow();
        if (fila < 0 || fila >= vuelosMostrados.size()) {
            JOptionPane.showMessageDialog(this, "Seleccioná primero un vuelo de la tabla.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Vuelo seleccionado = vuelosMostrados.get(fila);
        int cantPasajeros = (Integer) spPasajeros.getValue();

        Window owner = SwingUtilities.getWindowAncestor(this);
        DialogoReservaPasajeros dlg = new DialogoReservaPasajeros(
                owner, authService, reservaService, pagoService,
                seleccionado, cantPasajeros, () -> {
                    ejecutarBusqueda();
                    if (onReservaCompletada != null) {
                        onReservaCompletada.run();
                    }
                });
        dlg.setVisible(true);
    }
}
