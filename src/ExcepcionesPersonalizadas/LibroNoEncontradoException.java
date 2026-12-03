package ExcepcionesPersonalizadas;

/**
 * Se lanza cuando el código de libro indicado no existe en el catálogo.
 *
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class LibroNoEncontradoException extends Exception {

    public LibroNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}