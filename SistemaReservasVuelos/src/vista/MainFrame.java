package vista;

import logica.*;
import modelo.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private final AuthService authService;
    private final VueloService vueloService;
    private final ReservaService reservaService;
    private final PagoService pagoService;
    private final NotificacionService notificacionService;

    private PanelBusquedaVuelos panelBusqueda;
    private PanelMisReservas panelReservas;
    private PanelEstadoVuelos panelEstados;

    public MainFrame(AuthService authService, VueloService vueloService,
                     ReservaService reservaService, PagoService pagoService,
                     NotificacionService notificacionService) {
        this.authService = authService;
        this.vueloService = vueloService;
        this.reservaService = reservaService;
        this.pagoService = pagoService;
        this.notificacionService = notificacionService;
        construirUI();
    }

    private void construirUI() {
        Usuario u = authService.getUsuarioActual();
        setTitle("AeroReserva - Panel Principal (" + u.getNombre() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 660);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.FONDO);

        // Barra superior (Header)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARIO);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel lblMarca = new JLabel("AeroReserva  |  Gestión Integral de Vuelos");
        lblMarca.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblMarca.setForeground(Color.WHITE);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        derecha.setOpaque(false);

        JLabel lblUsuario = new JLabel("Sesión: " + u.getNombre() + " (" + u.getCorreo() + ")");
        lblUsuario.setFont(UITheme.FUENTE_NORMAL);
        lblUsuario.setForeground(new Color(220, 232, 245));

        JButton btnCorreos = UITheme.crearBotonSecundario("Notificaciones / Correos");
        JButton btnSalir = UITheme.crearBotonPeligro("Cerrar Sesión");

        derecha.add(lblUsuario);
        derecha.add(btnCorreos);
        derecha.add(btnSalir);

        header.add(lblMarca, BorderLayout.WEST);
        header.add(derecha, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Pestañas principales
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FUENTE_SUBTITULO);

        panelReservas = new PanelMisReservas(authService, reservaService, () -> {
            panelBusqueda.ejecutarBusqueda();
            panelEstados.recargar();
        });

        panelBusqueda = new PanelBusquedaVuelos(authService, vueloService, reservaService, pagoService, () -> {
            panelReservas.recargar();
            panelEstados.recargar();
        });

        panelEstados = new PanelEstadoVuelos(vueloService, () -> {
            panelBusqueda.ejecutarBusqueda();
            panelReservas.recargar();
        });

        tabs.addTab("  Buscar Vuelos  ", panelBusqueda);
        tabs.addTab("  Mis Reservas y Check-in  ", panelReservas);
        tabs.addTab("  Estado de Vuelos  ", panelEstados);

        root.add(tabs, BorderLayout.CENTER);

        btnCorreos.addActionListener(e ->
                new DialogoNotificaciones(this, notificacionService, u.getCorreo()).setVisible(true));

        btnSalir.addActionListener(e -> {
            authService.cerrarSesion();
            new LoginFrame(authService, vueloService, reservaService, pagoService, notificacionService)
                    .setVisible(true);
            dispose();
        });

        setContentPane(root);
    }
}
