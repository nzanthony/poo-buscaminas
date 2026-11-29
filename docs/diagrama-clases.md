# Diagrama de clases

## 1. Modelo

```mermaid
classDiagram
    class Serializable {
        <<interface>>
    }
    class Tablero {
        -FILAS : int$
        -COLUMNAS : int$
        -CANTIDAD_MINAS : int$
        -casillas : Casilla[][]
        -minaDescubierta : boolean
        +Tablero()
        ~Tablero(minas: List~Coordenada~)
        -generarMinasAleatorias()$ List~Coordenada~
        -colocarCasillasSeguras() void
        -contarMinasAlrededor(fila: int, columna: int) int
        -vecinas(fila: int, columna: int) List~Coordenada~
        ~hayMinaEn(fila: int, columna: int) boolean
        -estaDentro(fila: int, columna: int) boolean
        +descubrir(coordenada: Coordenada) void
        +alternarMarca(coordenada: Coordenada) void
        -revelarEnCascada(fila: int, columna: int) void
        -revelarMinas() void
        +getEstado() EstadoJuego
        -quedanCasillasSegurasCubiertas() boolean
        +getSimbolo(fila: int, columna: int) char
        +getFilas() int
        +getColumnas() int
    }
    class Casilla {
        <<abstract>>
        +SIMBOLO_CUBIERTA : char$
        +SIMBOLO_MARCADA : char$
        -descubierta : boolean
        -marcada : boolean
        +estaDescubierta() boolean
        +estaMarcada() boolean
        +descubrir() void
        +alternarMarca() void
        ~revelar() void
        +getSimbolo() char
        +esMina()* boolean
        +esVacia()* boolean
        #getSimboloDescubierta()* char
    }
    class CasillaMina {
        +SIMBOLO_MINA : char$
        +esMina() boolean
        +esVacia() boolean
        #getSimboloDescubierta() char
    }
    class CasillaSegura {
        +SIMBOLO_VACIA : char$
        -minasAlrededor : int
        +CasillaSegura(minasAlrededor: int)
        +esMina() boolean
        +esVacia() boolean
        #getSimboloDescubierta() char
    }
    class Coordenada {
        -FORMATO : String$
        -fila : int
        -columna : int
        +Coordenada(fila: int, columna: int)
        +desdeTexto(texto: String)$ Coordenada
        +getFila() int
        +getColumna() int
    }
    class EstadoJuego {
        <<enumeration>>
        EN_CURSO
        GANADO
        PERDIDO
    }

    Casilla <|-- CasillaMina
    Casilla <|-- CasillaSegura
    Casilla ..|> Serializable
    Tablero ..|> Serializable
    Tablero "1" *-- "100" Casilla : casillas
    Tablero ..> Coordenada : recibe y genera posiciones
    Tablero ..> EstadoJuego : calcula
```

## 2. Excepciones propias

```mermaid
classDiagram
    class Exception
    class CoordenadaInvalidaException {
        +CoordenadaInvalidaException(mensaje: String)
    }
    class CasillaYaDescubiertaException {
        +CasillaYaDescubiertaException(mensaje: String)
    }
    class CasillaMarcadaException {
        +CasillaMarcadaException(mensaje: String)
    }
    class Coordenada
    class Casilla {
        <<abstract>>
    }
    class Tablero

    Exception <|-- CoordenadaInvalidaException
    Exception <|-- CasillaYaDescubiertaException
    Exception <|-- CasillaMarcadaException
    Coordenada ..> CoordenadaInvalidaException : lanza en desdeTexto
    Casilla ..> CasillaYaDescubiertaException : lanza en descubrir y alternarMarca
    Casilla ..> CasillaMarcadaException : lanza en descubrir
    Tablero ..> CasillaYaDescubiertaException : propaga
    Tablero ..> CasillaMarcadaException : propaga
```

## 3. Persistencia

```mermaid
classDiagram
    class RepositorioJuego {
        <<interface>>
        +guardar(tablero: Tablero) void
        +cargar() Tablero
        +existe() boolean
        +eliminar() void
    }
    class RepositorioBinario {
        -ruta : Path
        +RepositorioBinario(ruta: Path)
        +guardar(tablero: Tablero) void
        +cargar() Tablero
        +existe() boolean
        +eliminar() void
    }
    class Tablero

    RepositorioBinario ..|> RepositorioJuego
    RepositorioJuego ..> Tablero : guarda y carga
```

## 4. Arquitectura MVC

```mermaid
classDiagram
    class Main {
        +main(args: String[])$ void
    }
    class ControladorJuego {
        -OPCION_NUEVA_PARTIDA : int$
        -OPCION_CONTINUAR : int$
        -COMANDO_GUARDAR : String$
        -COMANDO_SALIR : String$
        -PREFIJO_MARCA : char$
        -vista : VistaConsola
        -repositorio : RepositorioJuego
        +ControladorJuego(vista: VistaConsola, repositorio: RepositorioJuego)
        +iniciar() void
        -continuarPartida() boolean
        -jugarPartida(tablero: Tablero) boolean
        -guardarPartida(tablero: Tablero) boolean
        -borrarPartidaGuardada() void
        -esComando(entrada: String, comando: String) boolean
        -realizarJugada(tablero: Tablero, entrada: String) void
        -esMarca(entrada: String) boolean
    }
    class VistaConsola {
        -scanner : Scanner
        +mostrarBienvenida() void
        +mostrarInstrucciones() void
        +mostrarTablero(tablero: Tablero) void
        +leerTexto(mensaje: String) String
        +mostrarVictoria() void
        +mostrarDerrota() void
        +pedirOpcionMenu() int
        +mostrarMensaje(mensaje: String) void
        +mostrarError(mensaje: String) void
    }
    class RepositorioJuego {
        <<interface>>
    }
    class RepositorioBinario
    class Tablero
    class Coordenada
    class EstadoJuego {
        <<enumeration>>
    }

    RepositorioBinario ..|> RepositorioJuego
    Main ..> VistaConsola : crea
    Main ..> RepositorioBinario : crea
    Main ..> ControladorJuego : crea e inyecta dependencias
    ControladorJuego "1" --> "1" VistaConsola : vista
    ControladorJuego "1" --> "1" RepositorioJuego : repositorio
    ControladorJuego ..> Tablero : crea y juega
    ControladorJuego ..> Coordenada : convierte la entrada
    ControladorJuego ..> EstadoJuego : decide el flujo
    VistaConsola ..> Tablero : muestra
```