package Funcionamiento;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Entidad transaccional que gestiona plazos, retrasos y bloqueo de usuarios.
 * Fecha inicio = día del préstamo. Fecha final = día en que se devolvió el libro
 * (null mientras siga pendiente).
 * 
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class Prestamo {
    private String codigoPrestamo;
    private Libro libro;
    private Usuario usuario;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private String estado;

    public Prestamo(String codigoPrestamo, Libro libro, Usuario usuario) {
        this.codigoPrestamo = codigoPrestamo;
        this.libro = libro;
        this.usuario = usuario;
        this.fechaPrestamo = LocalDate.now();
        this.fechaDevolucion = null;
        this.estado = "Activo";
        this.libro.prestarEjemplar();
    }

    /**
     * Constructor para restaurar un préstamo guardado en CSV (formato anterior, sin fecha final).
     */
    public Prestamo(String codigoPrestamo, Libro libro, Usuario usuario, LocalDate fechaPrestamo, String estado) {
        this(codigoPrestamo, libro, usuario, fechaPrestamo, estado, null);
    }

    /**
     * Constructor para restaurar un préstamo guardado en CSV.
     * No descuenta stock: el inventario guardado ya refleja ese préstamo.
     */
    public Prestamo(String codigoPrestamo, Libro libro, Usuario usuario, LocalDate fechaPrestamo,
                    String estado, LocalDate fechaDevolucion) {
        this.codigoPrestamo = codigoPrestamo;
        this.libro = libro;
        this.usuario = usuario;
        this.fechaPrestamo = fechaPrestamo;
        this.estado = estado;
        this.fechaDevolucion = fechaDevolucion;
    }

    public void finalizarPrestamo() {
        this.fechaDevolucion = LocalDate.now();
        long diasTranscurridos = ChronoUnit.DAYS.between(fechaPrestamo, fechaDevolucion);
        
        if (diasTranscurridos > 7) {
            long diasTarde = diasTranscurridos - 7;
            this.estado = "Devuelto con Retraso (" + diasTarde + " días tarde)";
            // El usuario queda bloqueado automáticamente si se pasó de los 7 días
            this.usuario.setBloqueado(true);
        } else {
            this.estado = "Devuelto a Tiempo";
        }
        this.libro.devolverEjemplar();
    }

    public String getCodigoPrestamo() { return codigoPrestamo; }
    public Libro getLibro() { return libro; }
    public Usuario getUsuario() { return usuario; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDate fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    /** Texto para la tabla: la fecha final, "Pendiente" si aún no se devuelve o "Sin registro" en datos antiguos. */
    public String getFechaFinalTexto() {
        if (fechaDevolucion != null) return fechaDevolucion.toString();
        return estado.startsWith("Devuelto") ? "Sin registro" : "Pendiente";
    }
}