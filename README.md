# Buscaminas en consola — POO

Juego de Buscaminas para la terminal, escrito en Java con Maven. Proyecto de la asignatura **Programación Orientada a Objetos** (Universidad Politécnica Salesiana).

El tablero tiene 10x10 casillas (filas A–J, columnas 1–10) y 10 minas colocadas al azar. El objetivo es descubrir todas las casillas que no tienen minas. Se pierde al descubrir una mina.

## Funcionalidades

- Tablero en consola que se vuelve a mostrar después de cada acción.
- Selección de casillas por coordenada, por ejemplo `A5`.
- Números que indican cuántas minas hay en las 8 casillas vecinas.
- Revelado en cascada: al descubrir una casilla vacía se abren solas sus vecinas hasta llegar a casillas con número.
- Banderas para marcar las casillas sospechosas y no descubrirlas por accidente.
- Victoria al descubrir todas las casillas seguras y derrota al descubrir una mina, con todas las minas visibles al final.
- Guardado de la partida con serialización, manual (`G`) o automático al salir (`S`), y opción para continuarla desde el menú.

## Estructura del proyecto

```
poo-buscaminas/
├── pom.xml                              Java 17, JUnit 5 y Surefire
├── docs/
│   └── diagrama-clases.md               Diagramas UML en Mermaid
└── src/
    ├── main/java/ups/poo/buscaminas/
    │   ├── app/
    │   │   └── Main.java                Crea las dependencias y arranca el controlador
    │   ├── controlador/
    │   │   └── ControladorJuego.java    Menú, comandos y flujo de la partida
    │   ├── modelo/
    │   │   ├── Tablero.java             Matriz de casillas y reglas del juego
    │   │   ├── Casilla.java             Clase abstracta base
    │   │   ├── CasillaMina.java
    │   │   ├── CasillaSegura.java
    │   │   ├── Coordenada.java          Convierte el texto "A5" en fila y columna
    │   │   ├── EstadoJuego.java         EN_CURSO, GANADO o PERDIDO
    │   │   ├── excepciones/
    │   │   │   ├── CoordenadaInvalidaException.java
    │   │   │   ├── CasillaYaDescubiertaException.java
    │   │   │   └── CasillaMarcadaException.java
    │   │   └── persistencia/
    │   │       ├── RepositorioJuego.java      Interfaz
    │   │       └── RepositorioBinario.java    Implementación con serialización
    │   └── vista/
    │       └── VistaConsola.java        Dibuja el tablero, menús y mensajes
    └── test/java/ups/poo/buscaminas/modelo/
        ├── CoordenadaTest.java, TableroTest.java,
        │   CasillaMinaTest.java, CasillaSeguraTest.java
        └── persistencia/
            └── RepositorioBinarioTest.java
```

El diagrama de clases completo está en [`docs/diagrama-clases.md`](docs/diagrama-clases.md).

## Diseño

### Patrón MVC

| Capa | Responsabilidad |
|---|---|
| **Modelo** | Las reglas del juego: dónde están las minas, cuántas minas tiene cada casilla alrededor, la cascada, las banderas y si la partida está en curso, ganada o perdida. También la persistencia. No imprime ni lee del teclado. |
| **Vista** | Dibuja el tablero, los menús y los mensajes, y lee lo que escribe el jugador. Solo recibe del tablero el símbolo de cada casilla, así que no puede modificarlas. |
| **Controlador** | Interpreta cada entrada (coordenada, bandera, `G` o `S`), llama al modelo y decide qué mostrar según el estado de la partida. |

### Conceptos de POO aplicados

| Concepto | Dónde |
|---|---|
| **Encapsulamiento** | Todos los atributos son privados. `Casilla.revelar()` y el constructor de `Tablero` que recibe las minas no tienen modificador, para que solo los use su propio paquete. |
| **Herencia** | `Casilla` es abstracta y tiene dos subclases: `CasillaMina` y `CasillaSegura`. |
| **Polimorfismo** | El tablero llama a `getSimbolo()`, `esMina()` y `esVacia()` sin saber qué tipo de casilla es, y cada subclase responde a su manera (`X`, `V` o el número de minas). |
| **Interfaces** | `RepositorioJuego` define cómo se guarda y carga una partida; `RepositorioBinario` la implementa. |
| **Composición** | `Tablero` contiene la matriz `Casilla[10][10]`: las casillas se crean con el tablero y no existen fuera de él. |
| **Asociación** | `ControladorJuego` recibe la vista y el repositorio por el constructor. |
| **Paquetes** | `app`, `controlador`, `modelo` (con `excepciones` y `persistencia`) y `vista`. |

### Técnica de código limpio: KISS

La técnica elegida es **KISS** (*Keep It Simple, Stupid*), apoyada en **DRY** (*Don't Repeat Yourself*).

- **KISS:**
  - Las banderas se ponen escribiendo `F` antes de la coordenada (`FA5`) en lugar de abrir un menú en cada jugada.
  - La partida se guarda serializando el `Tablero` completo con una sola llamada a `writeObject`.
  - El estado de la partida no se guarda en un atributo aparte: `getEstado()` lo calcula a partir de las casillas, así nunca queda desactualizado.
  - Solo se crearon las clases que el juego necesita.
- **DRY:**
  - El recorrido de las 8 casillas vecinas está en un solo método, `vecinas()`, que usan tanto el conteo de minas como la cascada.
  - `realizarJugada()` concentra el manejo de errores de descubrir y de marcar.
  - Las reglas comunes a todas las casillas (estar cubierta, descubierta o marcada) están una sola vez, en `Casilla`.
- **Comentarios útiles:** Explican funcion y el porqué de las decisiones.

## Manejo de excepciones

| Excepción | Tipo | Cuándo ocurre | Qué ve el jugador |
|---|---|---|---|
| `CoordenadaInvalidaException` | Propia | El texto no tiene el formato letra + número (`hola`, `5A`, `A100`) | Mensaje con el formato correcto |
| `CasillaYaDescubiertaException` | Propia | Se descubre o se marca una casilla ya descubierta | Mensaje de error y la partida sigue |
| `CasillaMarcadaException` | Propia | Se intenta descubrir una casilla con bandera | Aviso de quitar la bandera primero |
| `ArrayIndexOutOfBoundsException` | De Java | La coordenada está fuera del tablero (`K1`, `A11`, `A0`) | Mensaje con el rango válido (A–J, 1–10) |
| `InputMismatchException` | De Java | Se escribe texto en el menú en lugar de un número | Se pide la opción otra vez |
| `IOException` | De Java | No se puede leer o escribir la partida guardada, o el archivo está dañado | Mensaje de error y se vuelve al menú |

Las excepciones propias heredan de `Exception`, así que el compilador obliga a manejarlas. Ningún error de entrada cierra el programa: cerrar la entrada con Ctrl+D o Ctrl+Z también se trata como salir.

## Persistencia

La partida se guarda en el archivo binario `partida.ser` mediante **serialización de objetos** (`ObjectOutputStream` y `ObjectInputStream`).

- **Qué se guarda:** el `Tablero` completo, con la posición de las minas, las casillas descubiertas, las banderas y si se pisó una mina. `Tablero` y `Casilla` implementan `Serializable` y declaran un `serialVersionUID` fijo.
- **Cuándo se guarda:** con el comando `G`, que guarda y sigue la partida, o automáticamente al salir con `S`.
- **Cuándo se borra:** al ganar o perder, porque una partida terminada no se puede continuar.
- **Errores:** si el archivo no existe, está dañado o contiene otro objeto, se informa al jugador y se vuelve al menú sin cerrar el programa.
- **Seguridad:** deserializar archivos de origen desconocido puede ejecutar código malicioso. El juego solo lee el archivo que él mismo crea en la carpeta local; no se debe cargar un `partida.ser` obtenido de otra fuente.

## Pruebas unitarias y TDD

Las pruebas están en `src/test/java` y usan **JUnit 5**. Cada función se desarrolló con el ciclo de TDD:

1. **Rojo:** escribir primero la prueba que describe el comportamiento esperado y comprobar que falla.
2. **Verde:** escribir el código mínimo para que pase.
3. **Refactorizar:** mejorar el código sin que las pruebas dejen de pasar.

Por ejemplo, para la cascada primero se escribió `casillaVaciaDescubreEnCascadaHastaLosNumeros`, que falló porque el tablero solo descubría la casilla elegida. Luego se implementó `revelarEnCascada`. Al final el recorrido de las vecinas que estaba duplicado en el conteo de minas pasó al método `vecinas()`.

Para que las pruebas no dependan del azar, `Tablero` tiene un constructor que recibe las posiciones de las minas. Varias pruebas usan una "pared" de 10 minas en la columna 3, que divide el tablero en dos zonas y permite comprobar dónde se detiene la cascada.

| Clase de prueba | Pruebas | Qué verifica |
|---|---|---|
| `CoordenadaTest` | 5 | Conversión de `A5` y `J10`, minúsculas y espacios, formatos inválidos, y que el rango lo controle el tablero |
| `CasillaMinaTest` | 4 | Que sea mina, que no sea vacía, y que oculte o muestre la `X` |
| `CasillaSeguraTest` | 10 | `V` o el número de minas, descubrir dos veces, y poner, quitar y respetar las banderas |
| `TableroTest` | 21 | 10 minas al azar, números con minas vecinas, diagonales y esquinas, cascada, victoria, derrota, banderas y coordenadas fuera del tablero |
| `RepositorioBinarioTest` | 7 | Guardar y cargar sin perder estado, `existe` y `eliminar`, y archivos inexistentes, dañados o con otro objeto |

En total son **47 pruebas**. `RepositorioBinarioTest` usa `@TempDir`, así que cada prueba trabaja en una carpeta temporal y no deja archivos en el proyecto. El controlador y la vista no tienen pruebas unitarias porque dependen del teclado y la pantalla; su comportamiento se comprobó jugando.

## Requisitos

- JDK 17 o superior.
- Maven 3.6 o superior para compilar y ejecutar las pruebas desde la terminal. También se puede usar un IDE con soporte para Maven (Eclipse, IntelliJ IDEA, NetBeans o VS Code con el Extension Pack for Java).
- Conexión a internet la primera vez, para que Maven descargue JUnit y sus plugins.

## Cómo clonar y ejecutar

```bash
git clone https://github.com/nzanthony/poo-buscaminas.git
cd poo-buscaminas
```

> La partida guardada (`partida.ser`) se crea en la carpeta desde la que se ejecuta el programa. Para continuar una partida, hay que ejecutarlo desde la misma carpeta, de preferencia la raíz del proyecto.

**VS Code**

1. Abrir la carpeta `poo-buscaminas` como raíz del workspace, no una carpeta superior.
2. Abrir `Main.java` y pulsar `Run` sobre el método `main`.

**Eclipse**

1. `File > Import > Maven > Existing Maven Projects` y seleccionar la carpeta clonada.
2. Si aparecen errores, clic derecho en el proyecto > `Maven > Update Project` (Alt+F5).
3. Clic derecho en `Main.java` > `Run As > Java Application`.

**Terminal con Maven**

```bash
mvn compile
java -cp target/classes ups.poo.buscaminas.app.Main
```

**Terminal sin Maven**

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out ups.poo.buscaminas.app.Main
```

## Cómo ejecutar las pruebas

Desde la raíz del proyecto:

```bash
mvn test
```

## Uso

**Menú principal**

![Menú principal](docs/img/menu-principal.png)

**Ejecución**

![Ejecución de una partida](docs/img/ejecucion.png)

**Fin de la partida (ganando)**

![Fin de la partida ganada](docs/img/fin-partida.png)

### Durante la partida

| Entrada | Acción |
|---|---|
| `A5` | Descubre la casilla de la fila A, columna 5 |
| `FA5` | Pone una bandera en A5, o la quita si ya tenía una |
| `G` | Guarda la partida y sigue jugando |
| `S` | Guarda la partida y sale del juego |

Se aceptan minúsculas y espacios alrededor (`fa5`, ` a5 `). `F5` sin otra letra es la coordenada fila F, columna 5, no una bandera.

### Símbolos del tablero

| Símbolo | Significado |
|---|---|
| (espacio) | Casilla cubierta |
| `V` | Casilla descubierta sin minas alrededor |
| `1`–`8` | Casilla descubierta con esa cantidad de minas alrededor |
| `F` | Casilla con bandera |
| `X` | Mina (se muestran todas al perder) |

## Limitaciones conocidas

- La primera jugada puede caer en una mina; el juego no garantiza que la primera casilla sea segura.
- Solo existe una partida guardada a la vez: guardar una partida nueva reemplaza la anterior.
- Si el programa se cierra de forma forzada (por ejemplo, cerrando la terminal), solo se conserva lo guardado con `G`.

## Autor

Anthony Narvaez — Ingeniería de Software, Universidad Politécnica Salesiana.