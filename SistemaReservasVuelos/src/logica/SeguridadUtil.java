package logica;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Pattern;

public final class SeguridadUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFONO_PATTERN =
            Pattern.compile("^[+]?[0-9\\s-]{7,18}$");
    private static final Pattern PASAPORTE_PATTERN =
            Pattern.compile("^[A-Za-z0-9]{6,12}$");

    private SeguridadUtil() {
    }

    public static String generarSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] hashed = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }

    public static boolean verificarPassword(String password, String salt, String expectedHash) {
        if (password == null || salt == null || expectedHash == null) {
            return false;
        }
        String candidate = hashPassword(password, salt);
        return MessageDigest.isEqual(
                candidate.getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8)
        );
    }

    public static String generarCodigoCorto(String prefijo) {
        String raw = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return prefijo + "-" + raw;
    }

    public static String generarTokenNumerico() {
        int code = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(code);
    }

    public static boolean esEmailValido(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && TELEFONO_PATTERN.matcher(telefono.trim()).matches();
    }

    public static boolean esPasswordSegura(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean tieneMayus = false;
        boolean tieneMinus = false;
        boolean tieneDigito = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) tieneMayus = true;
            else if (Character.isLowerCase(c)) tieneMinus = true;
            else if (Character.isDigit(c)) tieneDigito = true;
        }
        return tieneMayus && tieneMinus && tieneDigito;
    }

    public static boolean esPasaporteValido(String pasaporte) {
        return pasaporte != null && PASAPORTE_PATTERN.matcher(pasaporte.trim()).matches();
    }

    public static LocalDate parsearFechaNacimiento(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            LocalDate fecha = LocalDate.parse(texto.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            if (fecha.isAfter(LocalDate.now()) || fecha.isBefore(LocalDate.of(1900, 1, 1))) {
                return null;
            }
            return fecha;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static boolean esTarjetaValida(String numeroTarjeta) {
        if (numeroTarjeta == null) return false;
        String limpio = numeroTarjeta.replaceAll("[\\s-]", "");
        if (!limpio.matches("\\d{13,19}")) {
            return false;
        }
        // Algoritmo de Luhn
        int suma = 0;
        boolean alternar = false;
        for (int i = limpio.length() - 1; i >= 0; i--) {
            int n = Character.getNumericValue(limpio.charAt(i));
            if (alternar) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            suma += n;
            alternar = !alternar;
        }
        return suma % 10 == 0;
    }

    public static boolean esVencimientoValido(String mmAA) {
        if (mmAA == null) return false;
        try {
            YearMonth ym = YearMonth.parse(mmAA.trim(), DateTimeFormatter.ofPattern("MM/yy"));
            return !ym.isBefore(YearMonth.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean esCvvValido(String cvv) {
        return cvv != null && cvv.trim().matches("\\d{3,4}");
    }
}
