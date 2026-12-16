import logica.*;
import persistencia.GestorPersistencia;
import vista.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Si Nimbus no está disponible, usa el LookAndFeel por defecto
        }

        SwingUtilities.invokeLater(() -> {
            GestorPersistencia persistencia = new GestorPersistencia();
            NotificacionService notificacionService = new NotificacionService();
            AuthService authService = new AuthService(persistencia, notificacionService);
            VueloService vueloService = new VueloService(persistencia, notificacionService);
            ReservaService reservaService = new ReservaService(persistencia, notificacionService);
            PagoService pagoService = new PagoService(persistencia, notificacionService);

            LoginFrame login = new LoginFrame(
                    authService, vueloService, reservaService, pagoService, notificacionService);
            login.setVisible(true);
        });
    }
}
