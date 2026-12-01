package pe.unaj.pryprestamoequipos.service;

import pe.unaj.pryprestamoequipos.model.Equipo;
import pe.unaj.pryprestamoequipos.model.OrdenMantenimiento;
import pe.unaj.pryprestamoequipos.model.Prestamo;
import pe.unaj.pryprestamoequipos.model.SolicitudPrestamo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.TreeSet;

/**
 * Contiene las reglas del préstamo de equipos y utiliza las siete colecciones
 * del material de clase, cada una para una tarea concreta.
 */
public final class GestorPrestamos {

    private static final Comparator<OrdenMantenimiento> ORDEN_REPARACION = Comparator
            .comparingInt(OrdenMantenimiento::getPrioridad)
            .thenComparingLong(OrdenMantenimiento::getTurno);

    // ArrayList: inventario general; permite mostrar y recorrer todos los equipos.
    private final List<Equipo> inventario = new ArrayList<>();

    // LinkedList: historial de préstamos; el movimiento más reciente queda primero.
    private final LinkedList<Prestamo> historialPrestamos = new LinkedList<>();

    // HashSet: códigos de los equipos que están prestados en este momento.
    private final Set<String> equiposPrestados = new HashSet<>();

    // LinkedHashSet: estudiantes registrados, sin repetir y en orden de registro.
    private final Set<String> estudiantesRegistrados = new LinkedHashSet<>();

    // TreeSet: categorías ordenadas alfabéticamente para el selector de la ventana.
    private final TreeSet<String> categorias = new TreeSet<>();

    // ArrayDeque: solicitudes en espera; se conserva el orden de llegada (FIFO).
    private final Deque<SolicitudPrestamo> colaSolicitudes = new ArrayDeque<>();

    // PriorityQueue: las reparaciones urgentes se procesan antes que las leves.
    private final Queue<OrdenMantenimiento> colaMantenimiento = new PriorityQueue<>(ORDEN_REPARACION);

    private long siguientePrestamo = 1;
    private long siguienteSolicitud = 1;
    private long siguienteOrden = 1;

    public GestorPrestamos() {
        restaurarDatosDeEjemplo();
    }

    /** Registra un equipo nuevo en el inventario. */
    public void registrarEquipo(String codigo, String nombre, String categoria) {
        String codigoLimpio = limpiar(codigo).toUpperCase();
        String nombreLimpio = limpiar(nombre);
        String categoriaLimpia = limpiar(categoria);

        if (codigoLimpio.isEmpty() || nombreLimpio.isEmpty() || categoriaLimpia.isEmpty()) {
            throw new IllegalArgumentException("Completa el código, nombre y categoría del equipo.");
        }
        if (buscarEquipo(codigoLimpio) != null) {
            throw new IllegalArgumentException("Ya existe un equipo con el código " + codigoLimpio + ".");
        }

        inventario.add(new Equipo(codigoLimpio, nombreLimpio, categoriaLimpia));
        categorias.add(categoriaLimpia);
    }

    /**
     * Presta un equipo disponible de la categoría solicitada.
     * Si no hay unidades libres, deja la solicitud al final de la fila.
     */
    public String solicitarPrestamo(String codigoEstudiante, String nombreEstudiante, String categoria) {
        String codigo = limpiar(codigoEstudiante).toUpperCase();
        String nombre = limpiar(nombreEstudiante);
        String tipo = limpiar(categoria);

        if (codigo.isEmpty() || nombre.isEmpty() || tipo.isEmpty()) {
            throw new IllegalArgumentException("Completa el código, nombre y categoría del estudiante/equipo.");
        }
        if (!categorias.contains(tipo)) {
            throw new IllegalArgumentException("Selecciona una categoría válida.");
        }

        estudiantesRegistrados.add(codigo);
        Equipo disponible = buscarDisponible(tipo);

        if (disponible != null) {
            Prestamo nuevo = crearPrestamo(codigo, nombre, disponible);
            return "Préstamo registrado: " + nuevo.getCodigoPrestamo()
                    + " | Equipo asignado: " + disponible.getCodigo();
        }

        SolicitudPrestamo solicitud = new SolicitudPrestamo(
                String.format("SOL-%03d", siguienteSolicitud++), codigo, nombre, tipo
        );
        colaSolicitudes.offerLast(solicitud);
        return "No hay " + tipo + " disponible. Se agregó " + solicitud.getCodigoSolicitud()
                + " a la fila de espera.";
    }

    /** Devuelve un equipo prestado y, si existe, lo asigna a la solicitud más antigua compatible. */
    public String devolverEquipo(String codigoEquipo) {
        String codigo = limpiar(codigoEquipo).toUpperCase();
        Equipo equipo = buscarEquipo(codigo);

        if (equipo == null) {
            throw new IllegalArgumentException("No existe un equipo con el código " + codigo + ".");
        }
        if (!equiposPrestados.contains(codigo)) {
            throw new IllegalArgumentException("El equipo no figura como prestado.");
        }

        Prestamo prestamoActivo = buscarPrestamoActivo(codigo);
        if (prestamoActivo != null) {
            prestamoActivo.marcarDevuelto();
        }

        equiposPrestados.remove(codigo);
        equipo.marcarDisponible();

        // Se recorre la fila desde el inicio y se retira la primera solicitud de esta categoría.
        SolicitudPrestamo siguiente = buscarPrimeraSolicitud(equipo.getCategoria(), true);
        if (siguiente != null) {
            Prestamo asignado = crearPrestamo(
                    siguiente.getCodigoEstudiante(), siguiente.getNombreEstudiante(), equipo
            );
            return "Devolución registrada. El equipo " + codigo + " pasó a "
                    + siguiente.getNombreEstudiante() + " (" + asignado.getCodigoPrestamo() + ").";
        }

        return "Devolución registrada. El equipo " + codigo + " está disponible.";
    }

    /** Registra un problema y envía el equipo a la cola de mantenimiento. */
    public OrdenMantenimiento reportarMantenimiento(String codigoEquipo,
                                                     String descripcion,
                                                     int prioridad) {
        String codigo = limpiar(codigoEquipo).toUpperCase();
        String detalle = limpiar(descripcion);
        Equipo equipo = buscarEquipo(codigo);

        if (equipo == null) {
            throw new IllegalArgumentException("No existe un equipo con el código " + codigo + ".");
        }
        if (equiposPrestados.contains(codigo)) {
            throw new IllegalArgumentException("No se puede enviar a mantenimiento un equipo que está prestado.");
        }
        if (Equipo.MANTENIMIENTO.equals(equipo.getEstado())) {
            throw new IllegalArgumentException("Ese equipo ya tiene una reparación pendiente.");
        }
        if (detalle.isEmpty()) {
            throw new IllegalArgumentException("Escribe una descripción del problema.");
        }
        if (prioridad < 1 || prioridad > 3) {
            throw new IllegalArgumentException("La prioridad debe ser alta, media o baja.");
        }

        equipo.marcarMantenimiento();
        long turno = siguienteOrden;
        OrdenMantenimiento orden = new OrdenMantenimiento(
                String.format("MAN-%03d", siguienteOrden++), codigo, equipo.getNombre(),
                detalle, prioridad, turno
        );
        colaMantenimiento.offer(orden);
        return orden;
    }

    /** Consulta qué reparación se finalizará al pulsar el botón, sin quitarla. */
    public OrdenMantenimiento consultarSiguienteMantenimiento() {
        return colaMantenimiento.peek();
    }

    /** Atiende la reparación de mayor prioridad que esté esperando. */
    public OrdenMantenimiento finalizarSiguienteMantenimiento() {
        OrdenMantenimiento orden = colaMantenimiento.poll();
        if (orden == null) {
            return null;
        }

        Equipo equipo = buscarEquipo(orden.getCodigoEquipo());
        if (equipo != null) {
            equipo.marcarDisponible();
            SolicitudPrestamo siguiente = buscarPrimeraSolicitud(equipo.getCategoria(), true);
            if (siguiente != null) {
                Prestamo prestamo = crearPrestamo(
                        siguiente.getCodigoEstudiante(), siguiente.getNombreEstudiante(), equipo
                );
                orden.setResultado("La reparación terminó y el equipo se asignó a "
                        + siguiente.getNombreEstudiante() + " (" + prestamo.getCodigoPrestamo() + ").");
            }
        }
        return orden;
    }

    private Prestamo crearPrestamo(String codigoEstudiante, String nombreEstudiante, Equipo equipo) {
        equipo.marcarPrestado();
        equiposPrestados.add(equipo.getCodigo());
        estudiantesRegistrados.add(codigoEstudiante);

        Prestamo prestamo = new Prestamo(
                String.format("PRE-%03d", siguientePrestamo++),
                codigoEstudiante, nombreEstudiante, equipo
        );
        historialPrestamos.addFirst(prestamo);
        return prestamo;
    }

    public boolean haySolicitudesEnEspera(String categoria) {
        return buscarPrimeraSolicitud(categoria, false) != null;
    }

    private SolicitudPrestamo buscarPrimeraSolicitud(String categoria, boolean retirar) {
        Iterator<SolicitudPrestamo> iterador = colaSolicitudes.iterator();
        while (iterador.hasNext()) {
            SolicitudPrestamo solicitud = iterador.next();
            if (solicitud.getCategoria().equalsIgnoreCase(categoria)) {
                if (retirar) {
                    iterador.remove();
                }
                return solicitud;
            }
        }
        return null;
    }

    private Equipo buscarDisponible(String categoria) {
        for (Equipo equipo : inventario) {
            if (equipo.getCategoria().equalsIgnoreCase(categoria)
                    && Equipo.DISPONIBLE.equals(equipo.getEstado())
                    && !equiposPrestados.contains(equipo.getCodigo())) {
                return equipo;
            }
        }
        return null;
    }

    private Equipo buscarEquipo(String codigo) {
        for (Equipo equipo : inventario) {
            if (equipo.getCodigo().equalsIgnoreCase(codigo)) {
                return equipo;
            }
        }
        return null;
    }

    private Prestamo buscarPrestamoActivo(String codigoEquipo) {
        for (Prestamo prestamo : historialPrestamos) {
            if (prestamo.getEquipo().getCodigo().equalsIgnoreCase(codigoEquipo)
                    && prestamo.estaActivo()) {
                return prestamo;
            }
        }
        return null;
    }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    public List<Equipo> obtenerInventario() {
        return new ArrayList<>(inventario);
    }

    public List<Prestamo> obtenerPrestamosActivos() {
        List<Prestamo> activos = new ArrayList<>();
        for (Prestamo prestamo : historialPrestamos) {
            if (prestamo.estaActivo()) {
                activos.add(prestamo);
            }
        }
        return activos;
    }

    public List<Prestamo> obtenerHistorialPrestamos() {
        return new ArrayList<>(historialPrestamos);
    }

    public List<SolicitudPrestamo> obtenerSolicitudesEnEspera() {
        return new ArrayList<>(colaSolicitudes);
    }

    public List<OrdenMantenimiento> obtenerMantenimientosOrdenados() {
        List<OrdenMantenimiento> ordenes = new ArrayList<>(colaMantenimiento);
        ordenes.sort(ORDEN_REPARACION);
        return ordenes;
    }

    public List<String> obtenerCategorias() {
        return new ArrayList<>(categorias);
    }

    public List<String> obtenerEstudiantesRegistrados() {
        return new ArrayList<>(estudiantesRegistrados);
    }

    public int getCantidadEquipos() {
        return inventario.size();
    }

    public int getCantidadDisponibles() {
        int cantidad = 0;
        for (Equipo equipo : inventario) {
            if (Equipo.DISPONIBLE.equals(equipo.getEstado())) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public int getCantidadPrestados() {
        return equiposPrestados.size();
    }

    public int getCantidadEnMantenimiento() {
        return colaMantenimiento.size();
    }

    /** Carga un inventario ficticio para probar la aplicación desde el primer inicio. */
    public void cargarDatosDeEjemplo() {
        registrarEquipo("LAP-001", "Laptop Lenovo ThinkPad", "Laptop");
        registrarEquipo("LAP-002", "Laptop HP ProBook", "Laptop");
        registrarEquipo("LAP-003", "Laptop Dell Latitude", "Laptop");
        registrarEquipo("PRO-001", "Proyector Epson", "Proyector");
        registrarEquipo("PRO-002", "Proyector BenQ", "Proyector");
        registrarEquipo("TAB-001", "Tablet Samsung", "Tablet");
    }

    /** Restaura los datos iniciales de demostración. */
    public void restaurarDatosDeEjemplo() {
        inventario.clear();
        historialPrestamos.clear();
        equiposPrestados.clear();
        estudiantesRegistrados.clear();
        categorias.clear();
        colaSolicitudes.clear();
        colaMantenimiento.clear();
        siguientePrestamo = 1;
        siguienteSolicitud = 1;
        siguienteOrden = 1;
        cargarDatosDeEjemplo();
    }
}
