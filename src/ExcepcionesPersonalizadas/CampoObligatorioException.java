package ExcepcionesPersonalizadas;

/**
 * Se lanza cuando falta un dato obligatorio en un formulario o en una operación.
 *
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class CampoObligatorioException extends Exception {

    public CampoObligatorioException(String mensaje) {
        super(mensaje);
    }
}