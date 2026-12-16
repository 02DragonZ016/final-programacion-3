package vista;

import logica.NotificacionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class DialogoNotificaciones extends JDialog {

    public DialogoNotificaciones(Frame owner, NotificacionService notificacionService, String correoUsuario) {
        super(owner, "Bandeja de Correos y Notificaciones", true);
        construirUI(notificacionService, correoUsuario);
    }

    private void construirUI(NotificacionService notificacionService, String correoUsuario) {
        setSize(620, 440);
        setLocationRelativeTo(getOwner());

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(UITheme.FONDO);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lbl = new JLabel("Correos enviados a: " + correoUsuario);
        lbl.setFont(UITheme.FUENTE_SUBTITULO);
        lbl.setForeground(UITheme.PRIMARIO);
        root.add(lbl, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBorder(new EmptyBorder(10, 10, 10, 10));

        List<NotificacionService.MensajeCorreo> mensajes = notificacionService.getCorreosPorDestinatario(correoUsuario);
        if (mensajes.isEmpty()) {
            area.setText("No hay correos registrados en esta sesión todavía.\n"
                    + "Realizá una reserva, un check-in o actualizá el estado de un vuelo para ver las notificaciones aquí.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (NotificacionService.MensajeCorreo m : mensajes) {
                sb.append("================================================================\n");
                sb.append(m).append("\n\n");
            }
            area.setText(sb.toString());
            area.setCaretPosition(0);
        }

        root.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UITheme.FONDO);
        JButton btnCerrar = UITheme.crearBotonPrimario("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        footer.add(btnCerrar);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }
}
