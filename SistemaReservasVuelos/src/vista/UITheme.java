package vista;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public final class UITheme {

    public static final Color PRIMARIO = new Color(27, 54, 93);       // Azul marino aeronáutico
    public static final Color SECUNDARIO = new Color(0, 119, 182);    // Azul cielo intenso
    public static final Color FONDO = new Color(244, 246, 249);       // Gris muy claro
    public static final Color TARJETA = Color.WHITE;
    public static final Color BORDE = new Color(218, 224, 232);
    public static final Color TEXTO_OSCURO = new Color(33, 37, 41);
    public static final Color TEXTO_SUAVE = new Color(108, 117, 125);

    public static final Color EXITO = new Color(25, 135, 84);
    public static final Color ALERTA = new Color(217, 119, 6);
    public static final Color PELIGRO = new Color(200, 35, 51);

    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FUENTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FUENTE_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FUENTE_PEQUENA = new Font("SansSerif", Font.PLAIN, 11);

    private UITheme() {
    }

    public static JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_NEGRITA);
        btn.setBackground(SECUNDARIO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_NEGRITA);
        btn.setBackground(new Color(233, 238, 245));
        btn.setForeground(PRIMARIO);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new CompoundBorder(new LineBorder(BORDE, 1), new EmptyBorder(7, 14, 7, 14)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton crearBotonPeligro(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_NEGRITA);
        btn.setBackground(PELIGRO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static Border bordeTarjeta() {
        return new CompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(14, 16, 14, 16));
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(28);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setGridColor(new Color(235, 238, 242));
        tabla.getTableHeader().setFont(FUENTE_NEGRITA);
        tabla.getTableHeader().setBackground(PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setReorderingAllowed(false);
    }

    public static DefaultTableCellRenderer crearRendererEstado() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(FUENTE_NEGRITA);
                String val = value != null ? value.toString().toUpperCase() : "";
                if (!isSelected) {
                    if (val.contains("A TIEMPO") || val.contains("CONFIRMADA") || val.contains("CHECK-IN")) {
                        c.setForeground(EXITO);
                    } else if (val.contains("RETRASADO") || val.contains("PENDIENTE")) {
                        c.setForeground(ALERTA);
                    } else if (val.contains("CANCELAD") || val.contains("RECHAZAD")) {
                        c.setForeground(PELIGRO);
                    } else {
                        c.setForeground(TEXTO_OSCURO);
                    }
                }
                return c;
            }
        };
    }
}
