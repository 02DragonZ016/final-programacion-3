package vista;

import modelo.Pasajero;
import modelo.Reserva;
import modelo.Vuelo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class DialogoTarjetaEmbarque extends JDialog {

    public DialogoTarjetaEmbarque(Window owner, Reserva reserva) {
        super(owner, "Tarjeta de Embarque - " + reserva.getCodigoReserva(), ModalityType.APPLICATION_MODAL);
        construirUI(reserva);
    }

    private void construirUI(Reserva reserva) {
        setSize(560, 440);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(UITheme.FONDO);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel pass = new JPanel(new BorderLayout(8, 8));
        pass.setBackground(Color.WHITE);
        pass.setBorder(new LineBorder(UITheme.PRIMARIO, 2, true));

        // Cabecera Boarding Pass
        Vuelo v = reserva.getVuelo();
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.PRIMARIO);
        top.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel lblAero = new JLabel("TARJETA DE EMBARQUE  |  " + v.getAerolinea().toUpperCase());
        lblAero.setFont(UITheme.FUENTE_SUBTITULO);
        lblAero.setForeground(Color.WHITE);

        JLabel lblCod = new JLabel(reserva.getCodigoEmbarque());
        lblCod.setFont(UITheme.FUENTE_NEGRITA);
        lblCod.setForeground(new Color(144, 224, 239));

        top.add(lblAero, BorderLayout.WEST);
        top.add(lblCod, BorderLayout.EAST);
        pass.add(top, BorderLayout.NORTH);

        // Detalle central
        JTextArea detalle = new JTextArea();
        detalle.setEditable(false);
        detalle.setFont(new Font("Monospaced", Font.PLAIN, 13));
        detalle.setBorder(new EmptyBorder(12, 14, 12, 14));

        StringBuilder sb = new StringBuilder();
        sb.append("RESERVA   : ").append(reserva.getCodigoReserva())
          .append("       VUELO  : ").append(v.getCodigoVuelo()).append("\n");
        sb.append("ORIGEN    : ").append(v.getOrigen()).append("\n");
        sb.append("DESTINO   : ").append(v.getDestino()).append("\n");
        sb.append("SALIDA    : ").append(v.getHorarioFormateado())
          .append("   PUERTA : ").append(v.getPuertaEmbarque()).append("\n");
        sb.append("GRUPO     : ").append(reserva.getGrupoEmbarque())
          .append("          ESTADO : ").append(v.getEstado()).append("\n");
        sb.append("----------------------------------------------------------\n");
        sb.append("PASAJEROS Y ASIENTOS ASIGNADOS:\n");
        for (Pasajero p : reserva.getPasajeros()) {
            sb.append(String.format("  %-26s | Pasap: %-10s | Asiento: %s\n",
                    p.getNombreCompleto(), p.getNumeroPasaporte(), p.getAsientoAsignado()));
        }
        sb.append("----------------------------------------------------------\n");
        sb.append("  |||| ||| || |||| ||||| || ||| |||| ||| ||||| || ||||\n");
        sb.append("  ").append(reserva.getCodigoEmbarque()).append(" - DOCUMENTO VALIDO PARA EMBARQUE");
        detalle.setText(sb.toString());

        pass.add(new JScrollPane(detalle), BorderLayout.CENTER);
        root.add(pass, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UITheme.FONDO);
        JButton btnCerrar = UITheme.crearBotonPrimario("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        footer.add(btnCerrar);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }
}
