package ExcepcionesPersonalizadas;

/**
 * Se lanza cuando el código de usuario indicado no está registrado.
 *
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class UsuarioNoEncontradoException extends Exception {

    public UsuarioNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}