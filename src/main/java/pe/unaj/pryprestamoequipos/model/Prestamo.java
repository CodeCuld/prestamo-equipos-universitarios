package pe.unaj.pryprestamoequipos.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Representa el préstamo de un equipo a un estudiante. */
public class Prestamo {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // La fecha de devolucion queda vacia mientras el prestamo siga activo.
    private final String codigoPrestamo;
    private final String codigoEstudiante;
    private final String nombreEstudiante;
    private final Equipo equipo;
    private final LocalDateTime fechaPrestamo;
    private LocalDateTime fechaDevolucion;

    public Prestamo(String codigoPrestamo, String codigoEstudiante,
                    String nombreEstudiante, Equipo equipo) {
        this.codigoPrestamo = codigoPrestamo;
        this.codigoEstudiante = codigoEstudiante;
        this.nombreEstudiante = nombreEstudiante;
        this.equipo = equipo;
        this.fechaPrestamo = LocalDateTime.now();
    }

    public String getCodigoPrestamo() {
        return codigoPrestamo;
    }

    public String getCodigoEstudiante() {
        return codigoEstudiante;
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public String getFechaPrestamoTexto() {
        return fechaPrestamo.format(FORMATO);
    }

    public String getFechaDevolucionTexto() {
        return fechaDevolucion == null ? "-" : fechaDevolucion.format(FORMATO);
    }

    public boolean estaActivo() {
        return fechaDevolucion == null;
    }

    public void marcarDevuelto() {
        if (fechaDevolucion == null) {
            fechaDevolucion = LocalDateTime.now();
        }
    }

    public String getEstado() {
        return estaActivo() ? "ACTIVO" : "DEVUELTO";
    }
}
