package vista;

import logica.*;
import modelo.Pasajero;
import modelo.Reserva;
import modelo.Vuelo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DialogoReservaPasajeros extends JDialog {

    private final AuthService authService;
    private final ReservaService reservaService;
    private final PagoService pagoService;
    private final Vuelo vuelo;
    private final int cantidadPasajeros;
    private final Runnable onCompraExitosa;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelContenedor = new JPanel(cardLayout);

    private final List<JTextField> camposNombre = new ArrayList<>();
    private final List<JTextField> camposNacimiento = new ArrayList<>();
    private final List<JTextField> camposPasaporte = new ArrayList<>();
    private final List<JTextField> camposNacionalidad = new ArrayList<>();

    private JTextArea txtResumenConfirmacion;
    private Reserva preReservaActual;

    public DialogoReservaPasajeros(Window owner, AuthService authService,
                                   ReservaService reservaService, PagoService pagoService,
                                   Vuelo vuelo, int cantidadPasajeros, Runnable onCompraExitosa) {
        super(owner, "Reserva de Pasajes - Vuelo " + vuelo.getCodigoVuelo(), ModalityType.APPLICATION_MODAL);
        this.authService = authService;
        this.reservaService = reservaService;
        this.pagoService = pagoService;
        this.vuelo = vuelo;
        this.cantidadPasajeros = cantidadPasajeros;
        this.onCompraExitosa = onCompraExitosa;
        construirUI();
    }

    private void construirUI() {
        setSize(620, 520);
        setLocationRelativeTo(getOwner());

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(UITheme.FONDO);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        // Cabecera resumen del vuelo
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARIO);
        header.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lblInfo = new JLabel(String.format("%s | %s -> %s | %s | %d pasajero(s) | Total: $%,.2f",
                vuelo.getCodigoVuelo(), vuelo.getOrigen(), vuelo.getDestino(),
                vuelo.getHorarioFormateado(), cantidadPasajeros, vuelo.getPrecio() * cantidadPasajeros));
        lblInfo.setFont(UITheme.FUENTE_NEGRITA);
        lblInfo.setForeground(Color.WHITE);
        header.add(lblInfo, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Paso 1: Formulario dinámico de pasajeros
        panelContenedor.add(crearPasoPasajeros(), "PASAJEROS");
        // Paso 2: Confirmación de detalles antes de pagar
        panelContenedor.add(crearPasoConfirmacion(), "CONFIRMACION");

        root.add(panelContenedor, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel crearPasoPasajeros() {
        JPanel paso = new JPanel(new BorderLayout(10, 10));
        paso.setBackground(UITheme.FONDO);

        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setBackground(UITheme.FONDO);

        for (int i = 0; i < cantidadPasajeros; i++) {
            JPanel card = new JPanel(new GridBagLayout());
            card.setBackground(UITheme.TARJETA);
            card.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(UITheme.BORDE), "Pasajero " + (i + 1)));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 6, 4, 6);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JTextField txtNom = new JTextField(18);
            JTextField txtNac = new JTextField(10);
            txtNac.setToolTipText("dd/MM/yyyy");
            JTextField txtPas = new JTextField(12);
            JTextField txtNacPais = new JTextField("Argentina", 12);

            if (i == 0 && authService.getUsuarioActual() != null) {
                txtNom.setText(authService.getUsuarioActual().getNombre());
            }

            camposNombre.add(txtNom);
            camposNacimiento.add(txtNac);
            camposPasaporte.add(txtPas);
            camposNacionalidad.add(txtNacPais);

            gbc.gridy = 0;
            gbc.gridx = 0; card.add(new JLabel("Nombre completo:"), gbc);
            gbc.gridx = 1; gbc.weightx = 1.0; card.add(txtNom, gbc);
            gbc.gridx = 2; gbc.weightx = 0.0; card.add(new JLabel("Nacimiento (dd/MM/yyyy):"), gbc);
            gbc.gridx = 3; gbc.weightx = 0.6; card.add(txtNac, gbc);

            gbc.gridy = 1;
            gbc.gridx = 0; gbc.weightx = 0.0; card.add(new JLabel("Nro. Pasaporte:"), gbc);
            gbc.gridx = 1; gbc.weightx = 1.0; card.add(txtPas, gbc);
            gbc.gridx = 2; gbc.weightx = 0.0; card.add(new JLabel("Nacionalidad:"), gbc);
            gbc.gridx = 3; gbc.weightx = 0.6; card.add(txtNacPais, gbc);

            lista.add(card);
            lista.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(null);
        paso.add(scroll, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setBackground(UITheme.FONDO);
        JButton btnCancelar = UITheme.crearBotonSecundario("Cancelar");
        JButton btnContinuar = UITheme.crearBotonPrimario("Revisar Confirmación ->");

        btnCancelar.addActionListener(e -> dispose());
        btnContinuar.addActionListener(e -> validarYMostrarConfirmacion());

        botones.add(btnCancelar);
        botones.add(btnContinuar);
        paso.add(botones, BorderLayout.SOUTH);

        return paso;
    }

    private JPanel crearPasoConfirmacion() {
        JPanel paso = new JPanel(new BorderLayout(10, 10));
        paso.setBackground(UITheme.FONDO);

        JLabel lbl = new JLabel("Confirmá los detalles de tu reserva antes de pasar al pago:");
        lbl.setFont(UITheme.FUENTE_SUBTITULO);
        lbl.setForeground(UITheme.PRIMARIO);
        paso.add(lbl, BorderLayout.NORTH);

        txtResumenConfirmacion = new JTextArea();
        txtResumenConfirmacion.setEditable(false);
        txtResumenConfirmacion.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtResumenConfirmacion.setBorder(new EmptyBorder(10, 10, 10, 10));

        paso.add(new JScrollPane(txtResumenConfirmacion), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setBackground(UITheme.FONDO);
        JButton btnVolver = UITheme.crearBotonSecundario("<- Modificar Pasajeros");
        JButton btnIrAPagar = UITheme.crearBotonPrimario("Proceder al Pago");

        btnVolver.addActionListener(e -> cardLayout.show(panelContenedor, "PASAJEROS"));
        btnIrAPagar.addActionListener(e -> abrirPasarelaPago());

        botones.add(btnVolver);
        botones.add(btnIrAPagar);
        paso.add(botones, BorderLayout.SOUTH);

        return paso;
    }

    private void validarYMostrarConfirmacion() {
        List<Pasajero> pasajeros = new ArrayList<>();
        for (int i = 0; i < cantidadPasajeros; i++) {
            String nombre = camposNombre.get(i).getText().trim();
            LocalDate fechaNac = SeguridadUtil.parsearFechaNacimiento(camposNacimiento.get(i).getText());
            String pasaporte = camposPasaporte.get(i).getText().trim();
            String nacionalidad = camposNacionalidad.get(i).getText().trim();

            if (fechaNac == null) {
                JOptionPane.showMessageDialog(this,
                        "La fecha de nacimiento del Pasajero " + (i + 1) + " debe tener formato dd/MM/yyyy.",
                        "Dato inválido", JOptionPane.WARNING_MESSAGE);
                return;
            }
            pasajeros.add(new Pasajero(
                    SeguridadUtil.generarCodigoCorto("PAS"),
                    nombre, fechaNac, pasaporte, nacionalidad
            ));
        }

        try {
            preReservaActual = reservaService.crearPreReserva(
                    authService.getUsuarioActual(), vuelo, pasajeros);

            StringBuilder sb = new StringBuilder();
            sb.append("CÓDIGO DE PRE-RESERVA : ").append(preReservaActual.getCodigoReserva()).append("\n");
            sb.append("TITULAR DE CUENTA     : ").append(authService.getUsuarioActual().getNombre()).append("\n");
            sb.append("------------------------------------------------------------\n");
            sb.append("VUELO                 : ").append(vuelo.getCodigoVuelo())
              .append(" (").append(vuelo.getAerolinea()).append(")\n");
            sb.append("RUTA                  : ").append(vuelo.getOrigen())
              .append(" -> ").append(vuelo.getDestino()).append("\n");
            sb.append("SALIDA                : ").append(vuelo.getHorarioFormateado())
              .append(" | Duración: ").append(vuelo.getDuracionFormateada()).append("\n");
            sb.append("------------------------------------------------------------\n");
            sb.append("PASAJEROS:\n");
            int idx = 1;
            for (Pasajero p : preReservaActual.getPasajeros()) {
                sb.append("  ").append(idx++).append(". ").append(p.getNombreCompleto())
                  .append(" | Nac: ").append(p.getFechaNacimientoFormateada())
                  .append(" | Pasaporte: ").append(p.getNumeroPasaporte())
                  .append(" (").append(p.getNacionalidad()).append(")\n");
            }
            sb.append("------------------------------------------------------------\n");
            sb.append(String.format("TOTAL A PAGAR         : $%,.2f ARS\n", preReservaActual.getMontoTotal()));

            txtResumenConfirmacion.setText(sb.toString());
            cardLayout.show(panelContenedor, "CONFIRMACION");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error de validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirPasarelaPago() {
        DialogoPago dlgPago = new DialogoPago(this, pagoService, preReservaActual, () -> {
            if (onCompraExitosa != null) {
                onCompraExitosa.run();
            }
            dispose();
        });
        dlgPago.setVisible(true);
    }
}
