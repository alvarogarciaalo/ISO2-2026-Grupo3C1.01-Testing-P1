# ISO2-2026-Grupo3C1.01-Testing-P1

Problema 1: **aparcamiento**. Grupo **3C1.01**, curso 2026/27.

Segundo trabajo teórico y prácticas de testing. **Pareja 1 · Problema 1 · Paso 1: implementación del programa**, en la rama `develop`. Incluye el cálculo de tarifas y la interfaz de consola. El diseño y la implementación de pruebas corresponden a los pasos posteriores y están pendientes.

## Ejecución rápida

Desde la carpeta raíz del repositorio, con JDK 21 y Maven 3.9 o posterior:

```shell
mvn clean package
java -jar target/ISO2-2026-Grupo3C1.01-Testing-P1-0.1.0-SNAPSHOT.jar
```

La aplicación escribe con la codificación de la propia terminal, así que las tildes y la ñ se muestran correctamente sin configuración adicional. Si la terminal no admite el símbolo € (por ejemplo, la página de códigos 850 de Windows), el importe se muestra con «EUR».

Introduce día, mes, año, hora y minuto cuando se soliciten. Cada ejecución calcula una estancia; vuelve a ejecutar `java -jar ...` para calcular otra. Ejemplo: de 10:00 a 11:00 del mismo día, el importe es **1,50 €**.

## Requisitos

- JDK 21.
- Maven 3.9 o posterior.

## Estructura

```text
pom.xml
README.md
.gitignore
docs/
    enunciado.pdf
    README.md
src/
    main/java/aparcamiento/
    test/java/aparcamiento/
```

El paquete `aparcamiento.dominio` contiene la estancia inmutable, su excepción de validación y la calculadora. `aparcamiento.ui.ConsolaParkingUI` contiene el método `main`, lee los datos y muestra el importe, sin dependencias de la lógica de dominio hacia la consola.

## Uso y tarifas

Introducir por separado día, mes, año, hora y minuto de entrada y salida. Por ejemplo, entrada el 23/11/2026 a las 10:00 y salida ese mismo día a las 11:00: el resultado es 1,50 €. La consola permite corregir números y fechas inválidos. Una salida anterior a la entrada muestra un error de validación y termina el cálculo.

- Primeros 30 minutos gratuitos una sola vez por estancia.
- Cada minuto adicional iniciado cuesta 5 céntimos. El cálculo utiliza enteros `long` en céntimos para evitar errores de coma flotante; la consola convierte el resultado a euros y lo muestra con dos decimales.
- Máximo de 20 € por bloque de 24 horas desde la entrada, sin reiniciar la cortesía. Ejemplos: 24 horas = 20 €; 24 horas y 1 minuto = 20,05 €; 48 horas = 40 €.
- Cambiar de fecha a medianoche no inicia otro bloque. Se usan fechas locales (`LocalDateTime`), sin zona horaria.
- El método público es `CalculadoraAparcamiento.calcularCoste(LocalDateTime entrada, LocalDateTime salida)` y devuelve un `long` con el coste en céntimos. Los nulos y el orden incorrecto lanzan `EstanciaInvalidaException`, subclase de `IllegalArgumentException`, mediante el constructor de `Estancia`. Sus campos son privados y finales; los accesores devuelven objetos inmutables y no hay setters.

## Preparación para las fases posteriores

El proyecto conserva la configuración Maven de JUnit, Surefire y JaCoCo de la base inicial, pero todavía no contiene clases de pruebas. Los siguientes comandos se utilizarán en la fase de testing:

```shell
mvn clean verify
mvn site
```

- Surefire ejecutará las pruebas JUnit Jupiter de `src/test/java`.
- JaCoCo generará el informe en `target/site/jacoco/index.html` cuando existan pruebas y datos de ejecución.
- El mínimo configurado es el **80 % de cobertura de líneas**; un incumplimiento medido hará fallar `verify`.
- Maven Site generará `target/site/index.html`; el informe HTML de pruebas será `target/site/surefire.html` cuando existan pruebas.
- En el Paso 1 no se acredita cobertura ni se generan informes de resultados de pruebas.

## Organización del trabajo

| Paso | Pareja responsable | Componentes |
| --- | --- | --- |
| Implementación del programa | Pareja 1 | Álvaro García Alonso y Carlos González Navarro |
| Diseño de casos de prueba | Pareja 2 | Miguel Ángel Molina Soto e Iván Mozos Cabañas |
| Implementación de pruebas JUnit | Pareja 3 | Rodrigo Nieto de la Mata y Javier Sánchez-Bermejo Raez |

La implementación del programa se realiza en `develop`. La pareja encargada del Paso 3 deberá usar una rama `hotfix`, conforme al enunciado.

## Documentación

- [Enunciado](docs/enunciado.pdf).
- [Entregables pendientes](docs/README.md).
- [Repositorio principal del equipo](https://github.com/ivanmc28/ISO26-ISO2-3C1.01).

Repositorio del problema: [ISO2-2026-Grupo3C1.01-Testing-P1](https://github.com/alvarogarciaalo/ISO2-2026-Grupo3C1.01-Testing-P1).

Pendiente de verificar/completar en GitHub: compartir con los miembros del equipo y el profesor, y enlazar los tres repositorios desde la sección «Parte Testing» de la wiki del repositorio principal.
