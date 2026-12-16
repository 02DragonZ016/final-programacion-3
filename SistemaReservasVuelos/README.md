# AeroReserva — Sistema de Reservas y Gestión de Vuelos (Java + Swing)

Proyecto final para **Programación 3**. Aplicación de escritorio desarrollada en **Java** utilizando **Java Swing** para la interfaz gráfica, diseñada bajo una arquitectura en capas que separa estrictamente el **Modelo de Datos**, la **Persistencia**, la **Lógica de Negocio** y las **Vistas**.

---

## Arquitectura del Proyecto

```text
src/
├── Main.java                       # Punto de entrada e inyección de dependencias
├── modelo/                         # Entidades centrales y enumeraciones
│   ├── Usuario.java
│   ├── Vuelo.java
│   ├── Pasajero.java
│   ├── Reserva.java
│   ├── Pago.java
│   ├── EstadoVuelo.java
│   ├── EstadoReserva.java
│   ├── MetodoPago.java
│   └── EstadoPago.java
├── persistencia/                   # Almacenamiento local serializado y datos semilla
│   └── GestorPersistencia.java
├── logica/                         # Reglas de negocio, validaciones y seguridad
│   ├── AuthService.java
│   ├── VueloService.java
│   ├── ReservaService.java
│   ├── PagoService.java
│   ├── NotificacionService.java
│   └── SeguridadUtil.java
└── vista/                          # Interfaz gráfica en Java Swing
    ├── UITheme.java
    ├── LoginFrame.java
    ├── RegistroDialog.java
    ├── RecuperarPasswordDialog.java
    ├── MainFrame.java
    ├── PanelBusquedaVuelos.java
    ├── DialogoReservaPasajeros.java
    ├── DialogoPago.java
    ├── PanelMisReservas.java
    ├── DialogoTarjetaEmbarque.java
    ├── PanelEstadoVuelos.java
    └── DialogoNotificaciones.java
```

---

## Módulos Implementados

1. **Registro de Usuarios (`AuthService`, `RegistroDialog`)**:
   - Validación de nombre, formato de correo electrónico, teléfono, documento y fortaleza de contraseña (mínimo 8 caracteres, mayúscula, minúscula y dígito).
   - Almacenamiento seguro mediante hash **SHA-256 con salt aleatorio** (`SeguridadUtil`).
   - Envío de correo de confirmación simulado (`NotificacionService`).

2. **Inicio de Sesión y Recuperación (`AuthService`, `LoginFrame`, `RecuperarPasswordDialog`)**:
   - Verificación segura de credenciales contra la capa de persistencia.
   - Mantenimiento de sesión activa hasta que el usuario cierra sesión.
   - Restablecimiento de contraseña mediante código temporal de 6 dígitos con vencimiento de 15 minutos.

3. **Búsqueda de Vuelos (`VueloService`, `PanelBusquedaVuelos`)**:
   - Filtrado por origen, destino, fecha de viaje (`dd/MM/yyyy`) y cantidad de pasajeros.
   - Ordenamiento por precio, horario de salida, duración o aerolínea.

4. **Reserva de Pasajes (`ReservaService`, `DialogoReservaPasajeros`)**:
   - Carga dinámica de datos por cada pasajero (nombre completo, fecha de nacimiento, pasaporte único y nacionalidad).
   - Pantalla de confirmación previa con el resumen completo antes de pasar al pago.

5. **Compra de Pasajes (`PagoService`, `DialogoPago`)**:
   - Soporte para Tarjeta de Crédito, Tarjeta de Débito (validación con algoritmo de Luhn, fecha de vencimiento y CVV) y Transferencia Bancaria.
   - Registro de transacción (`Pago`), descuento automático de asientos y envío de recibo por correo.

6. **Gestión de Reservas y Check-in (`ReservaService`, `PanelMisReservas`, `DialogoTarjetaEmbarque`)**:
   - Listado separado de reservas **actuales** y **pasadas / canceladas**.
   - **Cancelación con cálculo automático de reembolso**:
     - `100%` si el vuelo fue cancelado por la aerolínea o si se cancela con 7+ días de anticipación.
     - `70%` entre 48 horas y 7 días previos.
     - `30%` con menos de 48 horas de anticipación.
   - **Cambio de vuelo** con recalculo de tarifa y disponibilidad.
   - **Check-in en línea** con asignación automática de asientos y emisión de **Tarjeta de Embarque**.

7. **Información y Estado de Vuelos (`VueloService`, `PanelEstadoVuelos`, `DialogoNotificaciones`)**:
   - Tablero en vivo con horarios, puertas de embarque y estados (`A tiempo`, `Retrasado`, `Cancelado`).
   - Simulador de actualización de estado que dispara notificaciones automáticas por correo a todos los pasajeros con reservas activas en ese vuelo.

---

## Cómo Compilar y Ejecutar

### Requisitos
- **Java JDK 11 o superior** (probado con JDK 17). No requiere librerías externas ni servidores de base de datos adicionales.

### Desde la terminal / consola
Ubicado en la carpeta raíz del proyecto (`SistemaReservasVuelos/`):

```bash
# 1. Crear carpeta de salida para los .class
mkdir -p out

# 2. Compilar todo el proyecto
javac -encoding UTF-8 -d out $(find src -name "*.java")

# 3. Ejecutar la aplicación
java -cp out Main
```

*(En Windows PowerShell)*:
```powershell
mkdir out -Force
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } > sources.txt
javac -encoding UTF-8 -d out "@sources.txt"
java -cp out Main
```

### Desde un IDE (IntelliJ IDEA / Eclipse / NetBeans)
1. Abrir o importar la carpeta `SistemaReservasVuelos` como proyecto Java.
2. Marcar `src/` como carpeta de código fuente (*Sources Root*).
3. Ejecutar `src/Main.java`.

---

## Credenciales de Prueba (Usuario Demo)
Al iniciar por primera vez, el sistema crea la carpeta `data/` con vuelos precargados y un usuario de prueba:
- **Correo:** `demo@correo.com`
- **Contraseña:** `Demo1234!`
