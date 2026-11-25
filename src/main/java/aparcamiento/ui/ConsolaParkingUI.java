package aparcamiento.ui;

import aparcamiento.dominio.CalculadoraAparcamiento;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.Scanner;

public class ConsolaParkingUI {

    private final CalculadoraAparcamiento calculadora;
    private final Scanner scanner;

    public ConsolaParkingUI(CalculadoraAparcamiento calculadora, Scanner scanner) {
        this.calculadora = calculadora;
        this.scanner = scanner;
    }

    public void iniciar() {
        System.out.println("=== SISTEMA DE COBRO DE APARCAMIENTO ===");
        try {
            LocalDateTime entrada = leerFechaHora("ENTRADA");
            LocalDateTime salida = leerFechaHora("SALIDA");

            long importeCentimos = calculadora.calcularCoste(entrada, salida);
            double importeEuros = importeCentimos / 100.0;

            System.out.println("----------------------------------------");
            System.out.printf("Importe total a abonar: %.2f €%n", importeEuros);
            System.out.println("----------------------------------------");

        } catch (IllegalArgumentException e) {
            System.err.println("Error de validación: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado en la aplicación: " + e.getMessage());
        }
    }

    public LocalDateTime leerFechaHora(String tipoFecha) {
        while (true) {
            System.out.println("\nIntroduzca los datos de la fecha y hora de " + tipoFecha + ":");
            int dia = leerEntero("  Día (1-31): ");
            int mes = leerEntero("  Mes (1-12): ");
            int anio = leerEntero("  Año (ej. 2026): ");
            int hora = leerEntero("  Hora (0-23): ");
            int minuto = leerEntero("  Minuto (0-59): ");

            try {
                return LocalDateTime.of(anio, mes, dia, hora, minuto);
            } catch (DateTimeException e) {
                System.out.println("La fecha u hora introducida no es válida en el calendario (" + e.getMessage() + "). Inténtelo de nuevo.");
            }
        }
    }

    private int leerEntero(String etiqueta) {
        while (true) {
            System.out.print(etiqueta);
            String texto = scanner.nextLine().strip();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("  Error: debe introducir un número entero válido.");
            }
        }
    }

    public static void main(String[] args) {
        // La terminal debe usar UTF-8 para mostrar el euro y los caracteres acentuados.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        try (Scanner scanner = new Scanner(System.in)) {
            CalculadoraAparcamiento calculadora = new CalculadoraAparcamiento();
            ConsolaParkingUI ui = new ConsolaParkingUI(calculadora, scanner);
            ui.iniciar();
        }
    }
}
