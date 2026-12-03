package ExcepcionesPersonalizadas;

/**
 * Se lanza cuando el código de préstamo indicado no existe.
 *
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class PrestamoNoEncontradoException extends Exception {

    public PrestamoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}