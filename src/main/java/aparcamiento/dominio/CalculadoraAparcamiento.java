package aparcamiento.dominio;

import java.time.Duration;
import java.time.LocalDateTime;

public final class CalculadoraAparcamiento {
    private static final long MINUTOS_DIA = 24 * 60;
    private static final long MINUTOS_GRATUITOS = 30;
    private static final long PRECIO_MINUTO_CENTIMOS = 5;
    private static final long MAXIMO_DIARIO_CENTIMOS = 2000;

    /*
     * Calcula el precio por bloques de 24 horas desde la entrada. Los primeros
     * 30 minutos de la estancia son gratis; cada minuto adicional iniciado se cobra
    */
    public long calcularCoste(LocalDateTime entrada, LocalDateTime salida) {
        Estancia estancia = new Estancia(entrada, salida);
        Duration duracion = Duration.between(estancia.getEntrada(), estancia.getSalida());
        long minutos = duracion.toMinutes();

        if (!duracion.minusMinutes(minutos).isZero()) {
            minutos++;
        }

        long diasCompletos = minutos / MINUTOS_DIA;
        long minutosRestantes = minutos % MINUTOS_DIA;

        // Cada bloque completo alcanza el máximo incluso descontando la cortesía inicial.
        long minutosFacturables;
        if (diasCompletos == 0 && minutosRestantes <= MINUTOS_GRATUITOS) {
            minutosFacturables = 0;
        } else if (diasCompletos == 0 && minutosRestantes > MINUTOS_GRATUITOS) {
            minutosFacturables = minutosRestantes - MINUTOS_GRATUITOS;
        } else {
            minutosFacturables = minutosRestantes;
        }

        long costeParcial = Math.min(PRECIO_MINUTO_CENTIMOS * minutosFacturables, MAXIMO_DIARIO_CENTIMOS);

        return MAXIMO_DIARIO_CENTIMOS * diasCompletos + costeParcial;
    }
}
