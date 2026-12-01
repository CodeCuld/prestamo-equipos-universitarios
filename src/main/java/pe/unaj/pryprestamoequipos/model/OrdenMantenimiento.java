package pe.unaj.pryprestamoequipos.model;

/** Reporte de mantenimiento pendiente para un equipo. */
public class OrdenMantenimiento {
    // turno conserva el orden de llegada cuando dos reparaciones tienen igual prioridad.
    private final String codigoOrden;
    private final String codigoEquipo;
    private final String nombreEquipo;
    private final String descripcion;
    private final int prioridad;
    private final long turno;
    private String resultado = "La reparación terminó y el equipo quedó disponible.";

    public OrdenMantenimiento(String codigoOrden, String codigoEquipo,
                              String nombreEquipo, String descripcion,
                              int prioridad, long turno) {
        this.codigoOrden = codigoOrden;
        this.codigoEquipo = codigoEquipo;
        this.nombreEquipo = nombreEquipo;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.turno = turno;
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public String getCodigoEquipo() {
        return codigoEquipo;
    }

    public String getNombreEquipo() {
        return nombreEquipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public long getTurno() {
        return turno;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getTextoPrioridad() {
        return switch (prioridad) {
            case 1 -> "Alta";
            case 2 -> "Media";
            default -> "Baja";
        };
    }
}
