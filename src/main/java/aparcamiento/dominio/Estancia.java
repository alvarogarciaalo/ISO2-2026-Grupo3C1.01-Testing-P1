package aparcamiento.dominio;

import java.time.LocalDateTime;

public final class Estancia {
    private final LocalDateTime entrada;
    private final LocalDateTime salida;

    public Estancia(LocalDateTime entrada, LocalDateTime salida) {
        if (entrada == null || salida == null) {
            throw new EstanciaInvalidaException("La entrada y la salida no pueden ser nulas.");
        }
        if (salida.isBefore(entrada)) {
            throw new EstanciaInvalidaException("La salida no puede ser anterior a la entrada.");
        }
        this.entrada = entrada;
        this.salida = salida;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public LocalDateTime getSalida() {
        return salida;
    }
}
