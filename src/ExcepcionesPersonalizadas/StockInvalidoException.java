package ExcepcionesPersonalizadas;

/**
 * Se lanza cuando un ajuste de stock es inválido (cantidad cero o resultado negativo).
 *
 * @author Sistema Biblioteca
 * @version 4.0
 */
public class StockInvalidoException extends Exception {

    public StockInvalidoException(String mensaje) {
        super(mensaje);
    }
}