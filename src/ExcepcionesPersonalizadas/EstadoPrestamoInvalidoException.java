package ExcepcionesPersonalizadas;

/**
 * Se lanza cuando se intenta una operación que no corresponde al estado actual
 * del préstamo (p. ej. devolver un préstamo ya devuelto).
 *
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class EstadoPrestamoInvalidoException extends Exception {

    public EstadoPrestamoInvalidoException(String mensaje) {
        super(mensaje);
    }
}