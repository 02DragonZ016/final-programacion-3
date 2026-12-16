package logica;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificacionService {

    public static class MensajeCorreo {
        private final String fechaHora;
        private final String destinatario;
        private final String asunto;
        private final String cuerpo;

        public MensajeCorreo(String fechaHora, String destinatario, String asunto, String cuerpo) {
            this.fechaHora = fechaHora;
            this.destinatario = destinatario;
            this.asunto = asunto;
            this.cuerpo = cuerpo;
        }

        public String getFechaHora() {
            return fechaHora;
        }

        public String getDestinatario() {
            return destinatario;
        }

        public String getAsunto() {
            return asunto;
        }

        public String getCuerpo() {
            return cuerpo;
        }

        @Override
        public String toString() {
            return "[" + fechaHora + "] Para: " + destinatario + " | Asunto: " + asunto + "\n" + cuerpo;
        }
    }

    private final List<MensajeCorreo> historialCorreos = new ArrayList<>();
    private final Path logPath = Paths.get("data", "correos_enviados.log");

    public synchronized void enviarCorreo(String destinatario, String asunto, String cuerpo) {
        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        MensajeCorreo msg = new MensajeCorreo(fechaHora, destinatario, asunto, cuerpo);
        historialCorreos.add(0, msg);

        try {
            Files.createDirectories(logPath.getParent());
            String entrada = "--------------------------------------------------\n" + msg + "\n";
            Files.writeString(logPath, entrada, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // El registro en memoria sigue disponible aunque no pueda escribirse en disco
        }
    }

    public synchronized List<MensajeCorreo> getHistorialCorreos() {
        return Collections.unmodifiableList(new ArrayList<>(historialCorreos));
    }

    public synchronized List<MensajeCorreo> getCorreosPorDestinatario(String correo) {
        if (correo == null) return Collections.emptyList();
        List<MensajeCorreo> resultado = new ArrayList<>();
        for (MensajeCorreo m : historialCorreos) {
            if (m.getDestinatario().equalsIgnoreCase(correo.trim())) {
                resultado.add(m);
            }
        }
        return resultado;
    }
}
