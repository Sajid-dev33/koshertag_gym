package cl.duoc.gestion.excepciones;

public class CupoAgotadoException extends RuntimeException {
    public CupoAgotadoException(String mensaje) {
        super(mensaje);
    }
}
