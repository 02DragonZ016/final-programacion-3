package persistencia;

import logica.SeguridadUtil;
import modelo.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class GestorPersistencia {

    private static final String DIR_DATA = "data";
    private static final Path FILE_USUARIOS = Paths.get(DIR_DATA, "usuarios.dat");
    private static final Path FILE_VUELOS = Paths.get(DIR_DATA, "vuelos.dat");
    private static final Path FILE_RESERVAS = Paths.get(DIR_DATA, "reservas.dat");
    private static final Path FILE_PAGOS = Paths.get(DIR_DATA, "pagos.dat");

    private List<Usuario> usuarios;
    private List<Vuelo> vuelos;
    private List<Reserva> reservas;
    private List<Pago> pagos;

    public GestorPersistencia() {
        this.usuarios = new ArrayList<>();
        this.vuelos = new ArrayList<>();
        this.reservas = new ArrayList<>();
        this.pagos = new ArrayList<>();
        inicializar();
    }

    private synchronized void inicializar() {
        try {
            Files.createDirectories(Paths.get(DIR_DATA));
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de datos", e);
        }

        boolean primeraVez = !Files.exists(FILE_VUELOS) || !Files.exists(FILE_USUARIOS);
        if (primeraVez) {
            cargarDatosSemilla();
            guardarTodo();
        } else {
            cargarTodo();
        }
    }

    private void cargarDatosSemilla() {
        // Usuario demo para pruebas rápidas en el examen final
        String salt = SeguridadUtil.generarSalt();
        String hash = SeguridadUtil.hashPassword("Demo1234!", salt);
        Usuario demo = new Usuario("USR-DEMO01", "Sofía Martínez", "demo@correo.com",
                hash, salt, "+54 261 555-0192", "38451290");
        usuarios.add(demo);

        LocalDate hoy = LocalDate.now();

        // Vuelos variados (nacionales e internacionales)
        vuelos.add(new Vuelo("AR-1420", "Mendoza", "Buenos Aires", hoy.plusDays(1),
                LocalTime.of(8, 30), 110, "Aerolíneas Argentinas", 98500.0, 120, "A4"));
        vuelos.add(new Vuelo("FB-5102", "Mendoza", "Buenos Aires", hoy.plusDays(1),
                LocalTime.of(14, 15), 105, "Flybondi", 64900.0, 140, "B2"));
        vuelos.add(new Vuelo("JA-3080", "Mendoza", "Buenos Aires", hoy.plusDays(2),
                LocalTime.of(19, 45), 110, "JetSMART", 71200.0, 130, "A1"));
        vuelos.add(new Vuelo("AR-1510", "Buenos Aires", "Córdoba", hoy.plusDays(1),
                LocalTime.of(10, 0), 80, "Aerolíneas Argentinas", 78000.0, 100, "C3"));
        vuelos.add(new Vuelo("LA-402", "Mendoza", "Santiago de Chile", hoy.plusDays(3),
                LocalTime.of(11, 20), 65, "LATAM Airlines", 135000.0, 150, "I2"));
        vuelos.add(new Vuelo("AR-1132", "Buenos Aires", "Madrid", hoy.plusDays(5),
                LocalTime.of(22, 30), 740, "Aerolíneas Argentinas", 920000.0, 260, "E7"));
        vuelos.add(new Vuelo("IB-6844", "Buenos Aires", "Madrid", hoy.plusDays(5),
                LocalTime.of(13, 15), 730, "Iberia", 985000.0, 280, "E2"));
        vuelos.add(new Vuelo("AA-900", "Buenos Aires", "Miami", hoy.plusDays(4),
                LocalTime.of(21, 0), 540, "American Airlines", 845000.0, 240, "D5"));
        vuelos.add(new Vuelo("AR-1680", "Buenos Aires", "Bariloche", hoy.plusDays(2),
                LocalTime.of(7, 45), 140, "Aerolíneas Argentinas", 112000.0, 160, "B6"));

        Vuelo vueloRetrasado = new Vuelo("JA-3115", "Córdoba", "Mendoza", hoy.plusDays(1),
                LocalTime.of(16, 40), 75, "JetSMART", 68500.0, 130, "A3");
        vueloRetrasado.setEstado(EstadoVuelo.RETRASADO);
        vueloRetrasado.setObservacionEstado("Demora operativa de 45 minutos");
        vuelos.add(vueloRetrasado);

        // Vuelo pasado para demostrar historial de reservas pasadas del usuario demo
        Vuelo vueloPasado = new Vuelo("AR-1401", "Buenos Aires", "Mendoza", hoy.minusDays(15),
                LocalTime.of(9, 10), 115, "Aerolíneas Argentinas", 91000.0, 120, "A2");
        vuelos.add(vueloPasado);

        List<Pasajero> pasPasado = new ArrayList<>();
        Pasajero p1 = new Pasajero("PAS-0001", "Sofía Martínez", LocalDate.of(1995, 4, 18), "AR384512", "Argentina");
        p1.setAsientoAsignado("12A");
        pasPasado.add(p1);

        Reserva resPasada = new Reserva("RES-PAS001", demo, vueloPasado, pasPasado);
        resPasada.setEstado(EstadoReserva.CHECK_IN_REALIZADO);
        resPasada.setCodigoEmbarque("BP-AR1401-12A");
        resPasada.setGrupoEmbarque("Grupo B");
        Pago pagoPasado = new Pago("TXN-PAS001", resPasada.getCodigoReserva(), 91000.0,
                MetodoPago.TARJETA_CREDITO, "4242", "Sofía Martínez");
        pagoPasado.setEstado(EstadoPago.APROBADO);
        resPasada.setPago(pagoPasado);

        reservas.add(resPasada);
        pagos.add(pagoPasado);
    }

    @SuppressWarnings("unchecked")
    private synchronized void cargarTodo() {
        usuarios = (List<Usuario>) leerObjeto(FILE_USUARIOS, new ArrayList<Usuario>());
        vuelos = (List<Vuelo>) leerObjeto(FILE_VUELOS, new ArrayList<Vuelo>());
        reservas = (List<Reserva>) leerObjeto(FILE_RESERVAS, new ArrayList<Reserva>());
        pagos = (List<Pago>) leerObjeto(FILE_PAGOS, new ArrayList<Pago>());
    }

    public synchronized void guardarTodo() {
        escribirObjeto(FILE_USUARIOS, usuarios);
        escribirObjeto(FILE_VUELOS, vuelos);
        escribirObjeto(FILE_RESERVAS, reservas);
        escribirObjeto(FILE_PAGOS, pagos);
    }

    private Object leerObjeto(Path path, Object fallback) {
        if (!Files.exists(path)) {
            return fallback;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(path)))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return fallback;
        }
    }

    private void escribirObjeto(Path path, Object obj) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(path)))) {
            oos.writeObject(obj);
        } catch (IOException e) {
            throw new RuntimeException("Error al persistir datos en " + path, e);
        }
    }

    public synchronized List<Usuario> getUsuarios() {
        return usuarios;
    }

    public synchronized List<Vuelo> getVuelos() {
        return vuelos;
    }

    public synchronized List<Reserva> getReservas() {
        return reservas;
    }

    public synchronized List<Pago> getPagos() {
        return pagos;
    }
}
