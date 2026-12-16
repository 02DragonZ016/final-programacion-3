package vista;

import logica.AuthService;
import modelo.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistroDialog extends JDialog {

    private final AuthService authService;
    private JTextField txtNombre;
    private JTextField txtCorreo;
    private JTextField txtTelefono;
    private JTextField txtDocumento;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmar;

    public RegistroDialog(Frame owner, AuthService authService) {
        super(owner, "Registro de Nuevo Usuario", true);
        this.authService = authService;
        construirUI();
    }

    private void construirUI() {
        setSize(450, 440);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(UITheme.FONDO);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblTitulo = new JLabel("Crear cuenta en AeroReserva");
        lblTitulo.setFont(UITheme.FUENTE_TITULO);
        lblTitulo.setForeground(UITheme.PRIMARIO);
        root.add(lblTitulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.TARJETA);
        form.setBorder(UITheme.bordeTarjeta());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNombre = new JTextField(20);
        txtCorreo = new JTextField(20);
        txtTelefono = new JTextField(20);
        txtDocumento = new JTextField(20);
        txtPassword = new JPasswordField(20);
        txtConfirmar = new JPasswordField(20);

        agregarCampo(form, gbc, 0, "Nombre completo:", txtNombre);
        agregarCampo(form, gbc, 1, "Correo electrónico:", txtCorreo);
        agregarCampo(form, gbc, 2, "Teléfono:", txtTelefono);
        agregarCampo(form, gbc, 3, "DNI / Pasaporte:", txtDocumento);
        agregarCampo(form, gbc, 4, "Contraseña:", txtPassword);
        agregarCampo(form, gbc, 5, "Confirmar contraseña:", txtConfirmar);

        JLabel lblHint = new JLabel("<html><i>Mín. 8 caracteres, 1 mayúscula, 1 minúscula y 1 número.</i></html>");
        lblHint.setFont(UITheme.FUENTE_PEQUENA);
        lblHint.setForeground(UITheme.TEXTO_SUAVE);
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        form.add(lblHint, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setBackground(UITheme.FONDO);
        JButton btnCancelar = UITheme.crearBotonSecundario("Cancelar");
        JButton btnRegistrar = UITheme.crearBotonPrimario("Registrarse");

        btnCancelar.addActionListener(e -> dispose());
        btnRegistrar.addActionListener(e -> registrar());

        acciones.add(btnCancelar);
        acciones.add(btnRegistrar);
        root.add(acciones, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JComponent comp) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(UITheme.FUENTE_NEGRITA);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        comp.setFont(UITheme.FUENTE_NORMAL);
        panel.add(comp, gbc);
    }

    private void registrar() {
        String pass = new String(txtPassword.getPassword());
        String conf = new String(txtConfirmar.getPassword());
        if (!pass.equals(conf)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Usuario u = authService.registrarUsuario(
                    txtNombre.getText(),
                    txtCorreo.getText(),
                    pass,
                    txtTelefono.getText(),
                    txtDocumento.getText()
            );
            JOptionPane.showMessageDialog(this,
                    "Cuenta creada correctamente para " + u.getNombre() + ".\n"
                            + "Se envió un correo de confirmación a " + u.getCorreo() + ".",
                    "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error en el registro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
