package vista;

import logica.*;
import modelo.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AuthService authService;
    private final VueloService vueloService;
    private final ReservaService reservaService;
    private final PagoService pagoService;
    private final NotificacionService notificacionService;

    private JTextField txtCorreo;
    private JPasswordField txtPassword;

    public LoginFrame(AuthService authService, VueloService vueloService,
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
        setTitle("AeroReserva - Inicio de Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UITheme.FONDO);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Encabezado
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(UITheme.FONDO);

        JLabel lblLogo = new JLabel("AeroReserva");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblLogo.setForeground(UITheme.PRIMARIO);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Sistema de Reservas y Gestión de Vuelos");
        lblSub.setFont(UITheme.FUENTE_NORMAL);
        lblSub.setForeground(UITheme.TEXTO_SUAVE);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(lblLogo);
        header.add(Box.createVerticalStrut(4));
        header.add(lblSub);
        root.add(header, BorderLayout.NORTH);

        // Tarjeta de Login
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.TARJETA);
        card.setBorder(UITheme.bordeTarjeta());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblCorreo = new JLabel("Correo electrónico:");
        lblCorreo.setFont(UITheme.FUENTE_NEGRITA);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(lblCorreo, gbc);

        txtCorreo = new JTextField(22);
        txtCorreo.setFont(UITheme.FUENTE_NORMAL);
        gbc.gridy = 1;
        card.add(txtCorreo, gbc);

        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(UITheme.FUENTE_NEGRITA);
        gbc.gridy = 2;
        card.add(lblPass, gbc);

        txtPassword = new JPasswordField(22);
        txtPassword.setFont(UITheme.FUENTE_NORMAL);
        gbc.gridy = 3;
        card.add(txtPassword, gbc);

        JButton btnIngresar = UITheme.crearBotonPrimario("Iniciar Sesión");
        gbc.gridy = 4;
        gbc.insets = new Insets(14, 6, 6, 6);
        card.add(btnIngresar, gbc);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        links.setBackground(UITheme.TARJETA);
        JButton btnRegistro = UITheme.crearBotonSecundario("Crear cuenta");
        JButton btnRecuperar = UITheme.crearBotonSecundario("Olvidé mi contraseña");
        links.add(btnRegistro);
        links.add(btnRecuperar);

        gbc.gridy = 5;
        gbc.insets = new Insets(6, 6, 4, 6);
        card.add(links, gbc);

        root.add(card, BorderLayout.CENTER);

        // Pie con credenciales demo
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.FONDO);
        JLabel lblDemo = new JLabel("<html><center>Usuario demo: <b>demo@correo.com</b> | Clave: <b>Demo1234!</b></center></html>");
        lblDemo.setFont(UITheme.FUENTE_PEQUENA);
        lblDemo.setForeground(UITheme.TEXTO_SUAVE);
        lblDemo.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(lblDemo, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        // Eventos
        btnIngresar.addActionListener(e -> intentarLogin());
        txtPassword.addActionListener(e -> intentarLogin());
        btnRegistro.addActionListener(e -> new RegistroDialog(this, authService).setVisible(true));
        btnRecuperar.addActionListener(e -> new RecuperarPasswordDialog(this, authService).setVisible(true));

        setContentPane(root);
    }

    private void intentarLogin() {
        try {
            Usuario usuario = authService.iniciarSesion(
                    txtCorreo.getText(),
                    new String(txtPassword.getPassword())
            );
            MainFrame mainFrame = new MainFrame(
                    authService, vueloService, reservaService, pagoService, notificacionService);
            mainFrame.setVisible(true);
            dispose();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error de autenticación", JOptionPane.ERROR_MESSAGE);
        }
    }
}
