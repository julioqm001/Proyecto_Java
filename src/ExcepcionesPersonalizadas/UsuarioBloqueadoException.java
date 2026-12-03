package ExcepcionesPersonalizadas;

/**
 * Se lanza al intentar realizar un préstamo a un usuario bloqueado
 * por multas o retrasos.
 *
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class UsuarioBloqueadoException extends Exception {

    public UsuarioBloqueadoException(String mensaje) {
        super(mensaje);
    }
}