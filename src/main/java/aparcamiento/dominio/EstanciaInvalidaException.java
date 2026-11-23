package aparcamiento.dominio;

// Indica que los tickets no permiten construir una estancia válida
public class EstanciaInvalidaException extends IllegalArgumentException {
    public EstanciaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
