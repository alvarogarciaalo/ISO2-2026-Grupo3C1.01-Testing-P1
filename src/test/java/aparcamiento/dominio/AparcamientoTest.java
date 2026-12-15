package aparcamiento.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AparcamientoTest {

    private static final LocalDateTime E0 = null;
    private static final LocalDateTime E1 = LocalDateTime.of(2026, 12, 15, 10, 0);
    private static final LocalDateTime E2 = LocalDateTime.of(2026, 12, 31, 23, 30);
    private static final LocalDateTime E3 = LocalDateTime.of(2028, 2, 29, 12, 0);
    private static final LocalDateTime SALIDA_VALIDA_POR_DEFECTO = LocalDateTime.of(2026, 12, 15, 10, 30);

    private CalculadoraAparcamiento calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraAparcamiento();
    }

    private static LocalDateTime calcularSalida(LocalDateTime entrada, Long minutos, long segundosExtra) {
        if (minutos == null) {
            return null;
        }
        LocalDateTime base = (entrada != null) ? entrada : SALIDA_VALIDA_POR_DEFECTO;
        return base.plusMinutes(minutos).plusSeconds(segundosExtra);
    }

    // =========================================================================
    // UNIDAD U1: Constructor y getters de Estancia
    // =========================================================================

    @Test
    @DisplayName("U1 - Constructor Estancia válido y getters")
    void testEstanciaValida() {
        LocalDateTime salida = E1.plusMinutes(15);
        Estancia estancia = new Estancia(E1, salida);
        assertEquals(E1, estancia.getEntrada());
        assertEquals(salida, estancia.getSalida());
    }

    @Test
    @DisplayName("U1 - Constructor Estancia con entrada nula")
    void testEstanciaEntradaNula() {
        assertThrows(EstanciaInvalidaException.class, () -> new Estancia(E0, SALIDA_VALIDA_POR_DEFECTO));
    }

    @Test
    @DisplayName("U1 - Constructor Estancia con salida nula")
    void testEstanciaSalidaNula() {
        assertThrows(EstanciaInvalidaException.class, () -> new Estancia(E1, null));
    }

    @Test
    @DisplayName("U1 - Constructor Estancia con salida anterior a entrada")
    void testEstanciaSalidaAnterior() {
        LocalDateTime salidaAnterior = E1.minusMinutes(1);
        assertThrows(EstanciaInvalidaException.class, () -> new Estancia(E1, salidaAnterior));
    }

    // =========================================================================
    // APARTADO 6: Cobertura Each Use (22 casos)
    // =========================================================================

    static Stream<Arguments> casosEachUse() {
        return Stream.of(
            Arguments.of(1,  E0, null,  0L, -1L),
            Arguments.of(2,  E1, -1L,   0L, -1L),
            Arguments.of(3,  E2, 0L,    0L, 0L),
            Arguments.of(4,  E3, 1L,    0L, 0L),
            Arguments.of(5,  E1, 15L,   0L, 0L),
            Arguments.of(6,  E2, 29L,   0L, 0L),
            Arguments.of(7,  E3, 30L,   0L, 0L),
            Arguments.of(8,  E1, 30L,   1L, 5L),
            Arguments.of(9,  E2, 31L,   0L, 5L),
            Arguments.of(10, E3, 200L,  0L, 850L),
            Arguments.of(11, E1, 429L,  0L, 1995L),
            Arguments.of(12, E2, 430L,  0L, 2000L),
            Arguments.of(13, E3, 431L,  0L, 2000L),
            Arguments.of(14, E1, 800L,  0L, 2000L),
            Arguments.of(15, E2, 1439L, 0L, 2000L),
            Arguments.of(16, E3, 1440L, 0L, 2000L),
            Arguments.of(17, E1, 1441L, 0L, 2005L),
            Arguments.of(18, E2, 1470L, 0L, 2150L),
            Arguments.of(19, E3, 1839L, 0L, 3995L),
            Arguments.of(20, E1, 1840L, 0L, 4000L),
            Arguments.of(21, E2, 2000L, 0L, 4000L),
            Arguments.of(22, E3, 2880L, 0L, 4000L)
        );
    }

    @ParameterizedTest(name = "Each Use Caso {0}: entrada={1}, min={2}, seg={3}")
    @MethodSource("casosEachUse")
    void testCoberturaEachUse(int caso, LocalDateTime entrada, Long minutos, long segundos, long esperado) {
        LocalDateTime salida = calcularSalida(entrada, minutos, segundos);
        if (esperado < 0) {
            assertThrows(EstanciaInvalidaException.class, () -> calculadora.calcularCoste(entrada, salida));
        } else {
            assertEquals(esperado, calculadora.calcularCoste(entrada, salida));
        }
    }

    // =========================================================================
    // APARTADO 7: Cobertura Pairwise / Producto Cartesiano (88 casos)
    // =========================================================================

    static Stream<Arguments> casosPairwise() {
        LocalDateTime[] entradas = { E0, E1, E2, E3 };
        Long[] salidasMin = {
            null, -1L, 0L, 1L, 15L, 29L, 30L, 30L, 31L, 200L, 429L,
            430L, 431L, 800L, 1439L, 1440L, 1441L, 1470L, 1839L, 1840L, 2000L, 2880L
        };
        long[] segundosExtra = {
            0L, 0L, 0L, 0L, 0L, 0L, 0L, 1L, 0L, 0L, 0L,
            0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L
        };
        long[] esperadosConEntradaValida = {
            -1L, -1L, 0L, 0L, 0L, 0L, 0L, 5L, 5L, 850L, 1995L,
            2000L, 2000L, 2000L, 2000L, 2000L, 2005L, 2150L, 3995L, 4000L, 4000L, 4000L
        };

        Stream.Builder<Arguments> builder = Stream.builder();
        for (LocalDateTime entrada : entradas) {
            for (int i = 0; i < salidasMin.length; i++) {
                long esperado = (entrada == null) ? -1L : esperadosConEntradaValida[i];
                builder.add(Arguments.of(entrada, salidasMin[i], segundosExtra[i], esperado));
            }
        }
        return builder.build();
    }

    @ParameterizedTest(name = "Pairwise: entrada={0}, min={1}, seg={2}")
    @MethodSource("casosPairwise")
    void testCoberturaPairwise(LocalDateTime entrada, Long minutos, long segundos, long esperado) {
        LocalDateTime salida = calcularSalida(entrada, minutos, segundos);
        if (esperado < 0) {
            assertThrows(EstanciaInvalidaException.class, () -> calculadora.calcularCoste(entrada, salida));
        } else {
            assertEquals(esperado, calculadora.calcularCoste(entrada, salida));
        }
    }

    // =========================================================================
    // APARTADOS 8 Y 9: Cobertura de Decisiones (A, B, C, D, E) y MC/DC (+A2, +G)
    // =========================================================================

    @Test
    @DisplayName("Decisiones & MC/DC - Caso A: entrada nula, salida válida (D1=V, a=V)")
    void testCasoA_EntradaNula() {
        assertThrows(EstanciaInvalidaException.class,
            () -> calculadora.calcularCoste(E0, SALIDA_VALIDA_POR_DEFECTO));
    }

    @Test
    @DisplayName("MC/DC - Caso A2: entrada válida, salida nula (D1=V, b=V)")
    void testCasoA2_SalidaNula() {
        assertThrows(EstanciaInvalidaException.class,
            () -> calculadora.calcularCoste(E1, null));
    }

    @Test
    @DisplayName("Decisiones & MC/DC - Caso B: salida anterior a entrada (D1=F, D2=V)")
    void testCasoB_SalidaAnterior() {
        assertThrows(EstanciaInvalidaException.class,
            () -> calculadora.calcularCoste(E1, E1.minusMinutes(1)));
    }

    @Test
    @DisplayName("Decisiones & MC/DC - Caso C: 15 min (D2=F, D3=F, D4=V)")
    void testCasoC_ZonaGratuita() {
        assertEquals(0L, calculadora.calcularCoste(E1, E1.plusMinutes(15)));
    }

    @Test
    @DisplayName("Decisiones & MC/DC - Caso D: 30 min 1 s (D3=V, D4=F, D5=V)")
    void testCasoD_FraccionMinutoPrimerDia() {
        assertEquals(5L, calculadora.calcularCoste(E1, E1.plusMinutes(30).plusSeconds(1)));
    }

    @Test
    @DisplayName("MC/DC - Caso G: 1470 min / 1 día y resto 30 (D4: c1=F, c2=V)")
    void testCasoG_SegundoDiaRestoTreinta() {
        assertEquals(2150L, calculadora.calcularCoste(E1, E1.plusMinutes(1470)));
    }

    @Test
    @DisplayName("Decisiones & MC/DC - Caso E: 1840 min / 1 día y resto 400 (D5=F)")
    void testCasoE_SegundoDiaTope() {
        assertEquals(4000L, calculadora.calcularCoste(E1, E1.plusMinutes(1840)));
    }
}