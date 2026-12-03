package ExcepcionesPersonalizadas;

/**
 * Se lanza al intentar prestar un libro que no tiene stock disponible.
 *
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class LibroNoDisponibleException extends Exception {

    public LibroNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}