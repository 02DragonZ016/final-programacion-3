package logica;

import modelo.Usuario;
import persistencia.GestorPersistencia;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private static class TokenRecuperacion {
        final String token;
        final LocalDateTime expiracion;

        TokenRecuperacion(String token, LocalDateTime expiracion) {
            this.token = token;
            this.expiracion = expiracion;
        }
    }

    private final GestorPersistencia persistencia;
    private final NotificacionService notificacionService;
    private Usuario usuarioActual;
    private final Map<String, TokenRecuperacion> tokensRecuperacion = new HashMap<>();

    public AuthService(GestorPersistencia persistencia, NotificacionService notificacionService) {
        this.persistencia = persistencia;
        this.notificacionService = notificacionService;
    }

    public Usuario registrarUsuario(String nombre, String correo, String password,
                                    String telefono, String documento) {
        if (nombre == null || nombre.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre completo debe tener al menos 3 caracteres.");
        }
        if (!SeguridadUtil.esEmailValido(correo)) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }
        if (!SeguridadUtil.esPasswordSegura(password)) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número.");
        }
        if (!SeguridadUtil.esTelefonoValido(telefono)) {
            throw new IllegalArgumentException("El número de teléfono debe tener entre 7 y 18 dígitos.");
        }
        if (documento == null || documento.trim().length() < 6) {
            throw new IllegalArgumentException("El documento de identidad es obligatorio (mínimo 6 caracteres).");
        }

        String correoNorm = correo.trim().toLowerCase();
        for (Usuario u : persistencia.getUsuarios()) {
            if (u.getCorreo().equalsIgnoreCase(correoNorm)) {
                throw new IllegalArgumentException("Ya existe una cuenta registrada con ese correo electrónico.");
            }
        }

        String salt = SeguridadUtil.generarSalt();
        String hash = SeguridadUtil.hashPassword(password, salt);
        Usuario nuevo = new Usuario(
                SeguridadUtil.generarCodigoCorto("USR"),
                nombre.trim(),
                correoNorm,
                hash,
                salt,
                telefono.trim(),
                documento.trim().toUpperCase()
        );

        persistencia.getUsuarios().add(nuevo);
        persistencia.guardarTodo();

        notificacionService.enviarCorreo(
                nuevo.getCorreo(),
                "Bienvenido/a a AeroReserva - Confirmación de Registro",
                "Hola " + nuevo.getNombre() + ",\n\n"
                        + "Tu cuenta en AeroReserva ha sido creada exitosamente.\n"
                        + "ID de usuario: " + nuevo.getId() + "\n"
                        + "Correo asociado: " + nuevo.getCorreo() + "\n\n"
                        + "Ya podés iniciar sesión para buscar y reservar vuelos."
        );

        return nuevo;
    }

    public Usuario iniciarSesion(String correo, String password) {
        if (correo == null || correo.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Ingresá tu correo electrónico y contraseña.");
        }
        String correoNorm = correo.trim().toLowerCase();

        for (Usuario u : persistencia.getUsuarios()) {
            if (u.getCorreo().equalsIgnoreCase(correoNorm)) {
                if (!u.isActivo()) {
                    throw new IllegalStateException("La cuenta se encuentra deshabilitada.");
                }
                if (SeguridadUtil.verificarPassword(password, u.getSalt(), u.getPasswordHash())) {
                    this.usuarioActual = u;
                    return u;
                }
                throw new IllegalArgumentException("Contraseña incorrecta.");
            }
        }
        throw new IllegalArgumentException("No existe ningún usuario registrado con ese correo.");
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public boolean haySesionActiva() {
        return usuarioActual != null;
    }

    public String solicitarRecuperacionPassword(String correo) {
        if (!SeguridadUtil.esEmailValido(correo)) {
            throw new IllegalArgumentException("Ingresá un correo electrónico válido.");
        }
        String correoNorm = correo.trim().toLowerCase();
        Usuario encontrado = null;
        for (Usuario u : persistencia.getUsuarios()) {
            if (u.getCorreo().equalsIgnoreCase(correoNorm)) {
                encontrado = u;
                break;
            }
        }
        if (encontrado == null) {
            throw new IllegalArgumentException("No existe una cuenta asociada a ese correo.");
        }

        String token = SeguridadUtil.generarTokenNumerico();
        tokensRecuperacion.put(correoNorm, new TokenRecuperacion(token, LocalDateTime.now().plusMinutes(15)));

        notificacionService.enviarCorreo(
                correoNorm,
                "AeroReserva - Código de recuperación de contraseña",
                "Hola " + encontrado.getNombre() + ",\n\n"
                        + "Recibimos una solicitud para restablecer tu contraseña.\n"
                        + "Tu código de verificación (válido por 15 minutos) es: " + token + "\n\n"
                        + "Si no realizaste esta solicitud, ignorá este mensaje."
        );
        return token;
    }

    public void restablecerPassword(String correo, String token, String nuevaPassword) {
        if (correo == null || token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Completá el correo y el código de verificación.");
        }
        String correoNorm = correo.trim().toLowerCase();
        TokenRecuperacion tr = tokensRecuperacion.get(correoNorm);
        if (tr == null || LocalDateTime.now().isAfter(tr.expiracion)) {
            tokensRecuperacion.remove(correoNorm);
            throw new IllegalArgumentException("El código de recuperación expiró o no fue solicitado.");
        }
        if (!tr.token.equals(token.trim())) {
            throw new IllegalArgumentException("El código de verificación es incorrecto.");
        }
        if (!SeguridadUtil.esPasswordSegura(nuevaPassword)) {
            throw new IllegalArgumentException(
                    "La nueva contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número.");
        }

        for (Usuario u : persistencia.getUsuarios()) {
            if (u.getCorreo().equalsIgnoreCase(correoNorm)) {
                String nuevoSalt = SeguridadUtil.generarSalt();
                String nuevoHash = SeguridadUtil.hashPassword(nuevaPassword, nuevoSalt);
                u.setSalt(nuevoSalt);
                u.setPasswordHash(nuevoHash);
                persistencia.guardarTodo();
                tokensRecuperacion.remove(correoNorm);

                notificacionService.enviarCorreo(
                        correoNorm,
                        "AeroReserva - Contraseña actualizada",
                        "Hola " + u.getNombre() + ",\n\nTu contraseña ha sido restablecida correctamente."
                );
                return;
            }
        }
        throw new IllegalArgumentException("Usuario no encontrado.");
    }
}
