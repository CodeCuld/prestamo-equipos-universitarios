package pe.unaj.pryprestamoequipos.model;

/** Representa un equipo que la universidad puede prestar. */
public class Equipo {
    public static final String DISPONIBLE = "DISPONIBLE";
    public static final String PRESTADO = "PRESTADO";
    public static final String MANTENIMIENTO = "MANTENIMIENTO";

    // Estos datos identifican al equipo; su estado puede cambiar durante el uso.
    private final String codigo;
    private final String nombre;
    private final String categoria;
    private String estado;

    public Equipo(String codigo, String nombre, String categoria) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.estado = DISPONIBLE;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getEstado() {
        return estado;
    }

    public void marcarPrestado() {
        estado = PRESTADO;
    }

    public void marcarDisponible() {
        estado = DISPONIBLE;
    }

    public void marcarMantenimiento() {
        estado = MANTENIMIENTO;
    }
}
