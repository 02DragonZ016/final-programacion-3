package vista;

import logica.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RecuperarPasswordDialog extends JDialog {

    private final AuthService authService;
    private JTextField txtCorreo;
    private JTextField txtToken;
    private JPasswordField txtNuevaPass;
    private JButton btnRestablecer;

    public RecuperarPasswordDialog(Frame owner, AuthService authService) {
        super(owner, "Recuperar Contraseña", true);
        this.authService = authService;
        construirUI();
    }

    private void construirUI() {
        setSize(440, 330);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(UITheme.FONDO);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblTitulo = new JLabel("Restablecimiento de Contraseña");
        lblTitulo.setFont(UITheme.FUENTE_TITULO);
        lblTitulo.setForeground(UITheme.PRIMARIO);
        root.add(lblTitulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.TARJETA);
        form.setBorder(UITheme.bordeTarjeta());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCorreo = new JTextField(18);
        JButton btnEnviarToken = UITheme.crearBotonSecundario("Enviar código");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        form.add(new JLabel("Correo:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        form.add(txtCorreo, gbc);
        gbc.gridx = 2; gbc.weightx = 0.2;
        form.add(btnEnviarToken, gbc);

        txtToken = new JTextField(18);
        txtNuevaPass = new JPasswordField(18);
        txtToken.setEnabled(false);
        txtNuevaPass.setEnabled(false);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        form.add(new JLabel("Código recibido:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 0.7;
        form.add(txtToken, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        form.add(new JLabel("Nueva contraseña:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 0.7;
        form.add(txtNuevaPass, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setBackground(UITheme.FONDO);
        JButton btnCerrar = UITheme.crearBotonSecundario("Cerrar");
        btnRestablecer = UITheme.crearBotonPrimario("Actualizar Contraseña");
        btnRestablecer.setEnabled(false);

        btnCerrar.addActionListener(e -> dispose());
        btnEnviarToken.addActionListener(e -> enviarCodigo());
        btnRestablecer.addActionListener(e -> restablecer());

        acciones.add(btnCerrar);
        acciones.add(btnRestablecer);
        root.add(acciones, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void enviarCodigo() {
        try {
            String token = authService.solicitarRecuperacionPassword(txtCorreo.getText());
            txtToken.setEnabled(true);
            txtNuevaPass.setEnabled(true);
            btnRestablecer.setEnabled(true);
            JOptionPane.showMessageDialog(this,
                    "Se envió un correo simulado con tu código de verificación.\n"
                            + "(Para pruebas en esta sesión, tu código es: " + token + ")",
                    "Código Enviado", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void restablecer() {
        try {
            authService.restablecerPassword(
                    txtCorreo.getText(),
                    txtToken.getText(),
                    new String(txtNuevaPass.getPassword())
            );
            JOptionPane.showMessageDialog(this,
                    "Tu contraseña se actualizó correctamente. Ya podés iniciar sesión.",
                    "Contraseña Restablecida", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
