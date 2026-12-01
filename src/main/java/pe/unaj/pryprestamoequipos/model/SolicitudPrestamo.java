package pe.unaj.pryprestamoequipos.model;

/** Solicitud que espera su turno cuando no hay un equipo disponible. */
public class SolicitudPrestamo {
    // La categoria permite asignar el siguiente equipo compatible al devolverlo.
    private final String codigoSolicitud;
    private final String codigoEstudiante;
    private final String nombreEstudiante;
    private final String categoria;

    public SolicitudPrestamo(String codigoSolicitud, String codigoEstudiante,
                             String nombreEstudiante, String categoria) {
        this.codigoSolicitud = codigoSolicitud;
        this.codigoEstudiante = codigoEstudiante;
        this.nombreEstudiante = nombreEstudiante;
        this.categoria = categoria;
    }

    public String getCodigoSolicitud() {
        return codigoSolicitud;
    }

    public String getCodigoEstudiante() {
        return codigoEstudiante;
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public String getCategoria() {
        return categoria;
    }
}
