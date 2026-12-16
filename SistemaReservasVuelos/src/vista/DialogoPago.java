package vista;

import logica.PagoService;
import modelo.MetodoPago;
import modelo.Pago;
import modelo.Reserva;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DialogoPago extends JDialog {

    private final PagoService pagoService;
    private final Reserva reserva;
    private final Runnable onPagoExitoso;

    private JComboBox<MetodoPago> cbMetodo;
    private JTextField txtTitular;
    private JTextField txtNumero;
    private JTextField txtVencimiento;
    private JPasswordField txtCvv;
    private JLabel lblNumero;
    private JLabel lblVenc;
    private JLabel lblCvv;

    public DialogoPago(Window owner, PagoService pagoService, Reserva reserva, Runnable onPagoExitoso) {
        super(owner, "Pasarela de Pago Segura", ModalityType.APPLICATION_MODAL);
        this.pagoService = pagoService;
        this.reserva = reserva;
        this.onPagoExitoso = onPagoExitoso;
        construirUI();
    }

    private void construirUI() {
        setSize(470, 400);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(UITheme.FONDO);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel resumen = new JPanel(new BorderLayout());
        resumen.setBackground(UITheme.PRIMARIO);
        resumen.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lblTotal = new JLabel(String.format("Reserva %s  |  Total a abonar: $%,.2f",
                reserva.getCodigoReserva(), reserva.getMontoTotal()));
        lblTotal.setFont(UITheme.FUENTE_SUBTITULO);
        lblTotal.setForeground(Color.WHITE);
        resumen.add(lblTotal, BorderLayout.CENTER);
        root.add(resumen, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.TARJETA);
        form.setBorder(UITheme.bordeTarjeta());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbMetodo = new JComboBox<>(MetodoPago.values());
        txtTitular = new JTextField(reserva.getUsuario().getNombre(), 20);
        txtNumero = new JTextField(20);
        txtVencimiento = new JTextField(8);
        txtVencimiento.setToolTipText("MM/AA");
        txtCvv = new JPasswordField(5);

        lblNumero = new JLabel("Número de tarjeta:");
        lblVenc = new JLabel("Vencimiento (MM/AA):");
        lblCvv = new JLabel("CVV:");

        gbc.gridy = 0; gbc.gridx = 0; gbc.weightx = 0.4;
        form.add(new JLabel("Método de pago:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        form.add(cbMetodo, gbc);

        gbc.gridy = 1; gbc.gridx = 0;
        form.add(new JLabel("Titular:"), gbc);
        gbc.gridx = 1;
        form.add(txtTitular, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        form.add(lblNumero, gbc);
        gbc.gridx = 1;
        form.add(txtNumero, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        form.add(lblVenc, gbc);
        gbc.gridx = 1;
        form.add(txtVencimiento, gbc);

        gbc.gridy = 4; gbc.gridx = 0;
        form.add(lblCvv, gbc);
        gbc.gridx = 1;
        form.add(txtCvv, gbc);

        cbMetodo.addActionListener(e -> actualizarCamposSegunMetodo());

        root.add(form, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setBackground(UITheme.FONDO);
        JButton btnCancelar = UITheme.crearBotonSecundario("Cancelar");
        JButton btnPagar = UITheme.crearBotonPrimario("Confirmar Compra");

        btnCancelar.addActionListener(e -> dispose());
        btnPagar.addActionListener(e -> procesar());

        botones.add(btnCancelar);
        botones.add(btnPagar);
        root.add(botones, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void actualizarCamposSegunMetodo() {
        MetodoPago metodo = (MetodoPago) cbMetodo.getSelectedItem();
        boolean esTarjeta = metodo != MetodoPago.TRANSFERENCIA;
        lblNumero.setText(esTarjeta ? "Número de tarjeta:" : "CBU / Alias bancario:");
        lblVenc.setVisible(esTarjeta);
        txtVencimiento.setVisible(esTarjeta);
        lblCvv.setVisible(esTarjeta);
        txtCvv.setVisible(esTarjeta);
    }

    private void procesar() {
        try {
            MetodoPago metodo = (MetodoPago) cbMetodo.getSelectedItem();
            Pago pago = pagoService.procesarPago(
                    reserva,
                    metodo,
                    txtNumero.getText(),
                    txtTitular.getText(),
                    txtVencimiento.getText(),
                    new String(txtCvv.getPassword())
            );
            JOptionPane.showMessageDialog(this,
                    "¡Compra confirmada!\n"
                            + "Transacción: " + pago.getIdTransaccion() + "\n"
                            + "Reserva: " + reserva.getCodigoReserva() + "\n"
                            + "Se envió el recibo y los detalles del vuelo a " + reserva.getUsuario().getCorreo() + ".",
                    "Pago Aprobado", JOptionPane.INFORMATION_MESSAGE);
            if (onPagoExitoso != null) {
                onPagoExitoso.run();
            }
            dispose();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error en el pago", JOptionPane.ERROR_MESSAGE);
        }
    }
}
