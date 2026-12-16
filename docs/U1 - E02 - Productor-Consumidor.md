# Unidad 1: Ejercicio 2 - Productor-consumidor (Java Swing + MVP)

Esta práctica simula el problema clásico del **productor-consumidor**: varios hilos producen unidades de uno o varios recursos compartidos y otros las consumen. Una ventana Swing permite configurar todas las opciones, iniciar, pausar y detener la simulación, y observar en tiempo real el stock de cada recurso y lo que hace cada hilo.

En este documento se repasan los conceptos necesarios, el UML del programa y los hilos que intervienen. Después se recorre el programa clase por clase:

- Conceptos previos
- Patrones de diseño
- Productor-consumidor UML
- Hilos aplicados
- Funcionamiento
- Recorrido por clases
- Pruebas

---

## Conceptos previos

### Arquitectura MVP

El programa se divide en **Model**, **View** y **Presenter**, comunicados por interfaces (`IModel`, `IView`, `IPresenter`).

**Regla principal:** la vista y el modelo nunca se hablan directamente; todo pasa por el presenter. Los datos que viajan entre ellos son `records` del paquete `config`, que ninguna de las dos capas posee.

```
MiProductorConsumidor/
└── src/
    ├── Main.java      → crea modelo, vista y presenter y los conecta
    ├── config/        → Config, enums (Estado, EstadoHilo, WaitMode, TipoSuceso) y las "fotos" ResourceInfo, HiloInfo y Suceso
    ├── model/         → Model, IModel, Watcher, Bitacora y Reloj
    │   ├── estados/   → EstadoSimulacion, Reposo, EnMarcha y EnPausa (patrón State)
    │   ├── hilos/     → Trabajador, Producer y Consumer (patrón Template Method)
    │   └── recurso/   → Resource y sus estrategias de sincronización (patrón Strategy)
    ├── presenter/     → Presenter e IPresenter
    └── view/          → View e IView
        ├── panel/     → ControlPanel, DetailPanel, PaintTask, TarjetaRecurso, TarjetaHilo, Leyenda y PanelBitacora
        └── estilo/    → Tema (colores y look and feel Nimbus)
```

### Recurso compartido y condición de carrera

Un **recurso compartido** es un dato que varios hilos leen y modifican a la vez; aquí, el stock de cada recurso.

`stock++` parece una sola operación, pero son tres: **leer** el valor, **calcular** el nuevo y **escribirlo**. Si dos productores lo hacen a la vez, uno puede pisar el resultado del otro:

| Paso | Productor A | Productor B | `stock` en memoria |
| :--- | :--- | :--- | :--- |
| 1 | lee → 5 | | 5 |
| 2 | | lee → 5 | 5 |
| 3 | calcula 5 + 1 = 6 | | 5 |
| 4 | | calcula 5 + 1 = 6 | 5 |
| 5 | escribe 6 | | 6 |
| 6 | | escribe 6 | **6** (debería ser 7) |

Se han producido dos unidades, pero el stock solo ha subido una: **se ha perdido una producción**. Esto es una **condición de carrera**: el resultado depende del orden en que se intercalen los hilos.

### `synchronized`

`synchronized` convierte un bloque de código en **sección crítica**: solo un hilo puede estar dentro a la vez y el resto espera en la puerta.

Cada objeto Java tiene un **cerrojo** (*lock*). Un método `synchronized` lo coge al entrar y lo suelta al salir. Un bloque `synchronized (this) { ... }` hace lo mismo, pero solo para ese trozo de código.

### `volatile`

`volatile` garantiza **visibilidad**: cuando un hilo cambia la variable, los demás ven el valor nuevo.

**No garantiza atomicidad**: en el paso 2 de la tabla, B ya lee el valor más reciente (5), porque A todavía no ha escrito. El problema es que los tres pasos se intercalan, y eso solo lo evita `synchronized`.

En el proyecto, `volatile` se usa en variables que **escribe un solo hilo** y leen otros: `contador`, `pausado` y `estadoHilo` de cada hilo, y `estado` del modelo.

### Dos formas de esperar: `sleep` y `wait` / `notifyAll`

Cuando un productor encuentra el stock lleno (o un consumidor vacío), tiene que esperar. Hay dos formas:

| | `sleep` | `wait` / `notifyAll` |
| :--- | :--- | :--- |
| **Cómo espera** | Comprueba, duerme 50 ms y vuelve a comprobar | Se bloquea hasta que otro hilo lo avisa |
| **Gasto de CPU** | Se despierta aunque nada haya cambiado (espera activa) | Ninguno mientras espera |
| **Cerrojo** | `sleep` **no lo suelta**: hay que dormir **fuera** del bloque `synchronized` | `wait()` lo suelta solo y lo recupera al despertar |
| **Restricción** | — | `wait()` y `notifyAll()` solo se pueden llamar con el cerrojo cogido |

Si un productor durmiera con `sleep` **dentro** del método `synchronized`, se quedaría con el cerrojo: el consumidor no podría entrar a consumir y el productor nunca encontraría hueco. Es como dormirse dentro del baño con la puerta cerrada.

`wait()` siempre va dentro de un **`while`**, no de un `if`: al despertar, otro hilo puede haberse adelantado y la condición puede seguir sin cumplirse.

### Control de stock

Con el control activo, el stock se mantiene entre un **mínimo** y un **máximo**: el productor no supera el máximo y el consumidor no baja del mínimo. Desactivado, los hilos ignoran los límites y el stock puede incluso ser negativo.

### Terminar hilos: `interrupt()` y `join()`

- **`interrupt()`** no mata al hilo: le avisa. Si está en `sleep()` o en `wait()`, salta una `InterruptedException`, y el hilo la usa como señal para terminar.
- **`join()`** hace que quien lo llama **espere** a que ese hilo haya terminado.

Al detener, primero se interrumpe **a todos** y después se hace `join()` de cada uno. Si se hiciera `interrupt()` + `join()` del mismo hilo en un solo bucle, los demás seguirían trabajando mientras se espera al primero, y terminarían uno detrás de otro.

### Hilos daemon

Un hilo **daemon** no impide que el programa termine: cuando solo quedan hilos daemon, la JVM se cierra. Así, al cerrar la ventana no quedan hilos trabajando por detrás. `setDaemon(true)` tiene que llamarse **antes** de `start()`; si no, lanza `IllegalThreadStateException`.

### Swing y el EDT

Swing tiene su propio hilo, el **EDT** (*Event Dispatch Thread*), que pinta la ventana y atiende los botones. Los componentes **no son seguros entre hilos**: solo el EDT debería tocarlos.

`SwingUtilities.invokeLater(tarea)` no ejecuta la tarea: la **mete en la cola** del EDT, que la ejecutará cuando le toque.

---

## Patrones de diseño

Además de MVP, el modelo usa tres patrones. Cada uno quita un `if` o un bloque de código repetido y lo convierte en clases:

| Patrón | Dónde | Qué resuelve |
| :--- | :--- | :--- |
| **Strategy** | `model.recurso`: `EstrategiaSincronizacion` con `EsperaWait`, `EsperaSleep` y `SinSync` | Los tres modos de sincronizar. `Resource` delega en la estrategia que le dan, en vez de elegir con un `if` en cada `producir()`/`consumir()`. Ver [Los tres modos](#los-tres-modos-patrón-strategy). |
| **Template Method** | `model.hilos`: `Trabajador` con `Producer` y `Consumer` | El bucle de los hilos (pausa, trabajar, elegir recurso, actuar) estaba copiado en las dos clases. Ahora está una vez en `Trabajador.run()`, y las hijas solo dicen qué hacen con el recurso. Ver [`Trabajador`](#trabajador-producer-y-consumer). |
| **State** | `model.estados`: `EstadoSimulacion` con `Reposo`, `EnMarcha` y `EnPausa` | Qué hacen Iniciar, Pausar y Detener depende del estado. El `Presenter` ya no pregunta el estado antes de mandar: el estado actual decide. Ver [Estados](#estados-patrón-state). |

---

## Productor-consumidor UML

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction BT
    class Main
    class IPresenter { <<interface>> }
    namespace presenter {
        class Presenter
    }
    namespace model {
        class Watcher
        class Model
        class Bitacora
        class Reloj { <<interface>> }
    }
    namespace model_estados {
        class EstadoSimulacion { <<interface>> }
        class Reposo
        class EnMarcha
        class EnPausa
    }
    namespace model_hilos {
        class Trabajador { <<abstract>> }
        class Producer
        class Consumer
    }
    namespace model_recurso {
        class Resource
        class EstrategiaSincronizacion { <<interface>> }
        class EsperaWait
        class EsperaSleep
        class SinSync
    }
    namespace config {
        class WaitMode { <<enum>> }
        class EstadoHilo { <<enum>> }
        class ResourceInfo { <<record>> }
        class Config { <<record>> }
        class HiloInfo { <<record>> }
        class Estado { <<enum>> }
        class Suceso { <<record>> }
    }
    class IModel { <<interface>> }
    class IView { <<interface>> }
    namespace view {
        class View
        class ControlPanel
        class DetailPanel
        class PaintTask
        class PanelBitacora
    }

    Presenter ..|> IPresenter
    Main ..> IModel
    Main ..> IView
    Trabajador --> Resource
    Producer --|> Trabajador
    Consumer --|> Trabajador
    Model --> EstadoSimulacion
    Reposo ..|> EstadoSimulacion
    EnMarcha ..|> EstadoSimulacion
    EnPausa ..|> EstadoSimulacion
    Model *-- Bitacora
    Model ..|> Reloj
    Bitacora --> Reloj
    Bitacora *-- Suceso
    Trabajador --> Bitacora
    Resource --> Bitacora
    DetailPanel *-- PanelBitacora
    View *-- DetailPanel
    Main ..> Presenter
    Model ..> Watcher
    Consumer --* Model
    IPresenter <-- View
    Model ..|> IModel
    Model *-- Resource
    Watcher --> Model
    Model *-- Producer
    Presenter --> IModel
    View ..> PaintTask
    ActionListener <.. ControlPanel
    IView <|.. View
    Resource --> EstrategiaSincronizacion
    EsperaWait ..|> EstrategiaSincronizacion
    EsperaSleep ..|> EstrategiaSincronizacion
    SinSync ..|> EstrategiaSincronizacion
    Model ..> EstrategiaSincronizacion : la elige
    View *-- ControlPanel
    View ..|> ActionListener
    IView <-- Presenter
```

Fíjate en que **ninguna flecha va de `view` a `model` ni al revés**: lo que comparten está en `config`.

---

## Hilos aplicados

| Hilo | Qué hace |
| :--- | :--- |
| **main** | Crea el modelo, la vista y el presenter, los conecta y llama a `view.start()`. Después termina. |
| **EDT** (hilo de Swing) | Pinta la ventana, atiende los botones y checkbox (`View.actionPerformed`) y ejecuta las `PaintTask`. |
| **Refresco de la vista** (uno) | Es el `run()` de `View`. Cada 100 ms pide los datos al presenter y encarga el pintado al EDT con `invokeLater`. |
| **Producer** (uno por productor) | Fabrica (duerme un tiempo aleatorio) y deja una unidad en uno de sus recursos, hasta llegar a su objetivo. El bucle es el de `Trabajador`. |
| **Consumer** (uno por consumidor) | Igual, pero retira unidades. |
| **Watcher** (uno por simulación) | Hace `join()` de todos los productores y consumidores. Cuando terminan, pone el estado en FINALIZADO (si no lo han detenido). |

`Trabajador` (y con ella `Producer` y `Consumer`), `Watcher` y `View` **implementan `Runnable`**: son la *tarea*. El `Thread` que la ejecuta se crea aparte con `new Thread(tarea)`. Todos se marcan como **daemon**.

---

## Funcionamiento

### El viaje de una unidad

```
Producer
 → comprueba la pausa
 → sleep aleatorio (fabrica)
 → elige un recurso de su lista
 → Resource.producir() → estrategia.producir(recurso) → stock + 1  (puede esperar si está lleno)

Consumer
 → igual, con Resource.consumir() → stock - 1

Hilo de refresco de View (cada 100 ms)
 → Presenter → Model.getResources() / getHilos()   (crea las "fotos")
 → invokeLater(new PaintTask(...))
 → EDT: DetailPanel.actualizar(...)                 (pinta)
```

### Fijo y variable

Cada hilo recibe una **lista de recursos**:

- **Fijo:** una lista con **un solo** recurso, repartidos en orden con `i % numRecursos`. Con 3 recursos, los productores 1, 2, 3, 4… van a R1, R2, R3, R1…
- **Variable:** la lista entera.

En cada vuelta el hilo elige uno al azar de **su** lista. Con un solo elemento siempre sale el mismo, así que `Producer` no necesita saber si es fijo o variable.

### Cómo se detecta una condición de carrera

Cada recurso guarda, además del stock, cuántas unidades se han **producido** y **consumido**. Con eso calcula el stock **esperado**:

```
esperado = mínimo + producidos - consumidos
```

Si el stock real no coincide con el esperado, alguna operación se ha perdido. La vista lo marca como **DESCUADRE**.

Los contadores `producidos` y `consumidos` se modifican **siempre con el cerrojo**, incluso en modo sin sincronización. Si no, también perderían unidades y el "esperado" no serviría para comparar.

### Los tres modos: patrón Strategy

| Sincronizado | Modo | Estrategia | Qué ocurre |
| :--- | :--- | :--- | :--- |
| Sí | `WAIT_NOTIFY` | `EsperaWait` | **Correcto.** Los hilos que no pueden actuar se bloquean con `wait()` sin gastar CPU. |
| Sí | `SLEEP` | `EsperaSleep` | **Correcto.** Los hilos comprueban cada 50 ms, durmiendo sin el cerrojo. |
| No | (siempre sleep) | `SinSync` | Aparecen **condiciones de carrera**: el stock real deja de coincidir con el esperado. |

Sin sincronización solo se puede esperar con `sleep`, porque `wait()` necesita el cerrojo.

Cada modo es una clase que implementa `EstrategiaSincronizacion` (**patrón Strategy**). `Resource` no sabe cuál le ha tocado: guarda la que recibe en el constructor y le delega `producir()` y `consumir()`. La elige `Model` una sola vez por simulación según el `Config`, y la **misma instancia** se comparte entre todos los recursos, porque las estrategias no guardan estado: todo lo que necesitan está en el `Resource` que reciben.

### Estados: patrón State

**De la simulación** (`Estado`): PARADO → EN_MARCHA ⇄ EN_PAUSA → DETENIDO o FINALIZADO.

```mermaid
stateDiagram-v2
    [*] --> PARADO
    PARADO --> EN_MARCHA: iniciar
    EN_MARCHA --> EN_PAUSA: pausar
    EN_PAUSA --> EN_MARCHA: iniciar (reanuda)
    EN_MARCHA --> DETENIDO: detener
    EN_PAUSA --> DETENIDO: detener
    EN_MARCHA --> FINALIZADO: Watcher, todos acaban
    DETENIDO --> EN_MARCHA: iniciar
    FINALIZADO --> EN_MARCHA: iniciar
```

- **DETENIDO**: el usuario ha pulsado Detener.
- **FINALIZADO**: todos los hilos han llegado a su objetivo. Lo pone el `Watcher`.

Cada estado es un objeto que implementa `EstadoSimulacion` (**patrón State**). `Model` guarda el actual y le pasa cada orden; el estado decide qué hacer:

| Estado (clase) | Iniciar | Pausar | Detener |
| :--- | :--- | :--- | :--- |
| `Reposo` (PARADO, DETENIDO o FINALIZADO) | `model.arrancar(config)` | nada | nada |
| `EnMarcha` | nada | `model.congelar()` | `model.parar()` |
| `EnPausa` | `model.continuar()` (reanuda) | nada | `model.parar()` |

PARADO, DETENIDO y FINALIZADO se comportan igual (solo se puede iniciar), así que son la misma clase `Reposo`, que guarda cuál de los tres valores del enum es para que la vista lo muestre.

**De cada hilo** (`EstadoHilo`): TRABAJANDO (en el `sleep` que simula fabricar), ESPERANDO (dentro de `producir()`/`consumir()`), PAUSA y ACABADO.

### Bitácora y cronómetro

La simulación lleva un **cronómetro** que no cuenta el tiempo en pausa y una **bitácora** con lo que va pasando, cada suceso con su instante:

| Tipo (`TipoSuceso`) | Sucesos |
| :--- | :--- |
| `INFO` | Simulación iniciada, Pausa, Reanudada |
| `OK` | `Productor-1 ha acabado`, Simulación finalizada |
| `AVISO` | Simulación detenida |
| `ERROR` | `Descuadre en R1` (solo la primera vez en cada recurso) |

La vista la muestra debajo de los hilos, cada línea con su minuto y segundo y el color de su tipo.

---

## Recorrido por clases

El programa se construye **de abajo hacia arriba**: primero el recurso, luego los hilos y el modelo, y al final la vista y el presenter.

```
config:     Config → Estado, EstadoHilo, WaitMode, TipoSuceso → ResourceInfo, HiloInfo, Suceso
Modelo:     Reloj → Bitacora → Resource → EstrategiaSincronizacion → EsperaWait, EsperaSleep, SinSync
            → Trabajador → Producer → Consumer → Watcher → EstadoSimulacion → Reposo, EnMarcha, EnPausa
            → IModel → Model
Presenter:  IPresenter → Presenter
Vista:      Tema → IView → ControlPanel → TarjetaRecurso, TarjetaHilo, Leyenda, PanelBitacora
            → DetailPanel → PaintTask → View
Arranque:   Main
```

### `Config`

Guarda **todos los ajustes** de una simulación. Lo crea `ControlPanel.getConfig()` al pulsar Iniciar.

```java
public record Config(
        int numProductores, int numConsumidores, int numRecursos,
        boolean productoresFijos, boolean consumidoresFijos,
        int tiempoProducirMin, int tiempoProducirMax,
        int tiempoConsumirMin, int tiempoConsumirMax,
        boolean producirIlimitado, int producirMin, int producirMax,
        boolean consumirIlimitado, int consumirMin, int consumirMax,
        boolean controlStock, WaitMode modoEspera, int stockMin, int stockMax,
        boolean sincronizado
) { }
```

- `record`: Java genera el constructor y un getter por campo, sin `get` delante (`config.stockMax()`).
- **Inmutable**: varios hilos lo leen a la vez sin `volatile` ni `synchronized`, porque nadie puede modificarlo.
- Está en `config` para que la vista y el modelo lo usen sin conocerse.

### `ResourceInfo` y `HiloInfo`

Las "**fotos**" que viajan del modelo a la vista. La vista no puede recibir un `Resource` ni un `Producer` (son del modelo y además podría llamar a `producir()`), así que recibe estos `records`.

```java
public record ResourceInfo(String nombre, int stock, int stockEsperado,
                           boolean descuadre, boolean fueraDeLimites) { }

public record HiloInfo(String nombre, int unidades, int objetivo, EstadoHilo estadoHilo) { }
```

- En `HiloInfo`, `objetivo` vale **−1** si el hilo es ilimitado.

### `Resource`

Es el **recurso compartido** (paquete `model.recurso`): guarda el stock y los contadores, y su monitor es el **cerrojo** que usan todas las estrategias. Lo que **no** decide es cómo se produce y se consume: lo delega en la `EstrategiaSincronizacion` que recibe al crearse.

```java
public Resource(int minimo, int maximo, String nombre, boolean controlStock,
                EstrategiaSincronizacion estrategia, Bitacora bitacora) { ... }

public void producir() throws InterruptedException {
    estrategia.producir(this);
    comprobarDescuadre();
}

public void consumir() throws InterruptedException {
    estrategia.consumir(this);
    comprobarDescuadre();
}
```

**Atributos**

- `stock`: unidades actuales. Empieza en el mínimo. Es `volatile` para que, en modo sin sincronización, los demás hilos vean el último valor.
- `producidos` y `consumidos`: totales acumulados, para el stock esperado.
- `controlStock`: si hay que respetar los límites, copiado del `Config`.
- `bitacora`: donde apunta el primer descuadre. `producir()` y `consumir()` llaman a `comprobarDescuadre()` al terminar, y `descuadreAvisado` hace que se apunte una sola vez por recurso.
- `estrategia`: la forma de producir y consumir. Sustituye a los antiguos `modoEspera` y `sincronizado`, y al `if` que elegía entre `producirWait()`, `producirSleep()` y `producirSinSync()`.

**`producir()` y `consumir()`**

- **No** son `synchronized`. Si lo fueran, la estrategia de sleep dormiría con el cerrojo cogido y nadie podría consumir. Cada estrategia coge el cerrojo cuando le toca.

**Métodos para las estrategias** (sin `public`: solo los ven las clases del paquete `model.recurso`)

| Método | Qué hace |
| :--- | :--- |
| `hayHueco()`, `hayStock()` | ¿Se puede producir / consumir? Sin control de stock, siempre `true`. |
| `anadir()`, `quitar()` | Cambian el stock y su contador. Las llama quien ya tiene el cerrojo. |
| `leerStock()`, `escribirStock(v)` | Solo para `SinSync`: leer y escribir por separado, sin cerrojo. |
| `contarProduccion()`, `contarConsumicion()` | `synchronized`: suman el contador aunque el stock vaya sin proteger. |

**Lecturas**

- `getStock()` y `getStockEsperado()` son `synchronized`: leen con el cerrojo y, en el caso del esperado, no mezclan un `producidos` "de antes" con un `consumidos` "de después".
- `hayDescuadre()`: stock real ≠ esperado.
- `fueraDeLimites()`: stock por debajo del mínimo o por encima del máximo.

### `EstrategiaSincronizacion` y sus tres clases

```java
public interface EstrategiaSincronizacion {
    void producir(Resource r) throws InterruptedException;
    void consumir(Resource r) throws InterruptedException;
}
```

Como el cerrojo es el del **recurso**, las estrategias escriben `synchronized (r)`, `r.wait()` y `r.notifyAll()`: si usaran el suyo propio, dos recursos con la misma estrategia se bloquearían entre sí.

**`EsperaWait` — con wait/notifyAll**

```java
public void producir(Resource r) throws InterruptedException {
    synchronized (r) {              // el candado es el del recurso, no el de esta clase
        while (!r.hayHueco()) {
            r.wait();
        }
        r.anadir();
        r.notifyAll();
    }
}
```

- Comprobar y modificar van dentro del mismo bloque: es atómico.
- `while (...) wait()`: si no cabe, el hilo **suelta el cerrojo** y se duerme, para que un consumidor pueda entrar. Es `while` y no `if` porque, al despertar, otro hilo puede haberse adelantado.
- `notifyAll()`: despierta a todos los hilos bloqueados en este recurso, y cada uno vuelve a comprobar su condición.

**`EsperaSleep` — con sleep**

```java
public void producir(Resource r) throws InterruptedException {
    while (true) {
        synchronized (r) {
            if (r.hayHueco()) {
                r.anadir();
                return;
            }
        }
        Thread.sleep(50);   // fuera del bloque
    }
}
```

- Comprobar y sumar van dentro de un **bloque** `synchronized`, así que siguen siendo una sección crítica.
- `Thread.sleep` va **fuera** del bloque, para no dormir con el cerrojo.
- No hace falta `notifyAll()`: en este modo nadie está en `wait()`.

**`SinSync` — sin sincronización**

```java
public void producir(Resource r) throws InterruptedException {
    while (!r.hayHueco()) {
        Thread.sleep(50);
    }
    int leido = r.leerStock();   // 1. leer
    leido = leido + 1;           // 2. calcular
    r.escribirStock(leido);      // 3. escribir
    r.contarProduccion();        // el contador SÍ protegido
}
```

- Los tres pasos se escriben por separado para que se vea dónde se puede colar otro hilo.
- `contarProduccion()` solo suma el contador con el cerrojo: el error se provoca en el stock, pero la referencia para detectarlo es fiable.

`consumir()` es igual en las tres, con `hayStock()`, `quitar()` y restando.

**Qué se gana con Strategy**

- `Resource` pasa de tener seis métodos de producir y consumir y un `if` en cada entrada a delegar en una línea.
- Cada modo se lee entero en su propia clase.
- Añadir otro modo (por ejemplo, con `ReentrantLock`) es una clase nueva y una línea en `Model.crearEstrategia()`, sin tocar `Resource`.

### `Trabajador`, `Producer` y `Consumer`

Productores y consumidores hacen lo mismo salvo una línea: uno llama a `producir()` y el otro a `consumir()`. Antes el bucle entero estaba copiado en las dos clases; ahora está una sola vez en la clase abstracta **`Trabajador`** (**patrón Template Method**):

```java
public abstract class Trabajador implements Runnable {

    /** El método plantilla: es final para que ninguna hija cambie el orden de los pasos. */
    @Override
    public final void run() {
        try {
            while (contador < objetivo) {
                while (pausado) {
                    this.estadoHilo = EstadoHilo.PAUSA;
                    Thread.sleep(50);
                }
                this.estadoHilo = EstadoHilo.TRABAJANDO;
                Thread.sleep(random.nextInt(tiempoMin, tiempoMax + 1));
                this.estadoHilo = EstadoHilo.ESPERANDO;

                Resource elegido = resources.get(random.nextInt(resources.size()));
                actuar(elegido);                    // el paso que cambia
                this.contador++;
            }
            this.estadoHilo = EstadoHilo.ACABADO;
            bitacora.registrar(TipoSuceso.OK, String.format("%s ha acabado", getNombre()));
        } catch (InterruptedException e) {
            this.estadoHilo = EstadoHilo.ACABADO;
        }
    }

    /** El paso que cambia: qué se hace con el recurso elegido. Puede quedarse esperando. */
    protected abstract void actuar(Resource r) throws InterruptedException;
}
```

```java
public class Producer extends Trabajador {
    @Override
    protected void actuar(Resource r) throws InterruptedException {
        r.producir();
    }
}
```

`Consumer` es igual, con `r.consumir()`. Los dos solo tienen el constructor (que pasa todo a `super`) y `actuar()`.

- **`run()` es `final`**: el orden de los pasos lo fija la base y ninguna hija lo puede cambiar. Solo pueden rellenar el hueco de `actuar()`.
- **`actuar()` es `protected abstract`**: la base sabe *cuándo* se actúa y la hija sabe *qué* se hace.
- **Dos bucles**: el de trabajo dura toda la vida del hilo; el de pausa solo da vueltas mientras `pausado` sea `true`. El "cartel" de pausa se mira al principio de cada vuelta.
- **Objetivo**: un número sorteado por el modelo dentro del rango, o `Integer.MAX_VALUE` si es ilimitado.
- **Tiempo aleatorio en cada vuelta**: `nextInt(min, max + 1)` incluye los dos extremos.
- **El recurso se elige en cada vuelta**, de su propia lista.
- **El `catch`**: Detener hace `interrupt()`. Si el hilo está en `sleep` o `wait`, salta la excepción y el hilo termina. No es un error, y por eso no se apunta en la bitácora: solo se apunta quien acaba su objetivo.
- **`volatile`** en `contador`, `pausado` y `estadoHilo`: los escribe un hilo y los leen otros.
- `getObjetivo()` devuelve −1 si es ilimitado, para que la vista no muestre 2147483647.
- Las listas de `Model` siguen siendo `List<Producer>` y `List<Consumer>`, porque la vista necesita saber el rol de cada hilo para colorearlo.

### `Watcher`

El **vigilante**: detecta cuándo termina la simulación por sí sola.

```java
@Override
public void run() {
    try {
        model.esperar();                                 // join() de todos los hilos
        if (model.getEstado() != Estado.DETENIDO) {
            model.setEstado(Estado.FINALIZADO);
        }
    } catch (InterruptedException e) {
        // si lo interrumpen, deja de vigilar
    }
}
```

- Va en su propio hilo para que el que pulsa Iniciar (el EDT) no se quede bloqueado en los `join()` y la ventana no se congele.
- `join()` no sabe **por qué** han terminado los hilos. Por eso `detener()` pone DETENIDO **antes** de interrumpir, y el vigilante lo respeta.

### `IModel`

El contrato del modelo. No importa nada de `model`: solo usa tipos de `config`.

```java
public interface IModel {
    void iniciar(Config config);   // en pausa, reanuda
    void detener();
    void pausar();
    int getContadorProd();
    int getContadorCon();
    int getStock();
    Estado getEstado();
    List<ResourceInfo> getResources();
    List<HiloInfo> getHilos();
    int getTiempoMs();
    List<Suceso> getSucesos();
}
```

- No hay `reanudar()`: con el patrón State, iniciar en pausa ya reanuda.

### `Model`

Crea los recursos y los hilos a partir del `Config`, lleva el cronómetro y la bitácora, y guarda el estado actual.

**Atributos**

- Tres listas de hilos: `hilos` (los `Thread`, para `interrupt()` y `join()`), `producers` y `consumers` (los `Runnable`, para leer contadores y estados). Un `Thread` no devuelve la tarea que ejecuta, por eso se guardan las dos cosas.
- `resources`: los recursos de la simulación actual.
- `estado`: un **`EstadoSimulacion`**, `volatile` porque lo cambian el EDT y el vigilante y lo lee el refresco. Empieza en `new Reposo(Estado.PARADO)`.
- `acumuladoMs` e `inicioTramo`: el cronómetro.
- `bitacora`: la `Bitacora` de la simulación.

**Las órdenes de `IModel` no miran el estado**: se lo pasan.

```java
@Override
public void iniciar(Config config) {
    estado.iniciar(this, config);
}

@Override
public void pausar() {
    estado.pausar(this);
}

@Override
public void detener() {
    estado.detener(this);
}

@Override
public Estado getEstado() {
    return estado.getTipo();      // la vista sigue recibiendo el enum
}
```

Los estados, a su vez, llaman a los métodos de `Model` que hacen el trabajo. Son públicos porque los estados están en otro paquete (`model.estados`), pero **no están en `IModel`**, así que el presenter no los ve. Cada uno deja puesto el estado siguiente:

**`arrancar(config)`** (lo llama `Reposo`)

1. Vacía la bitácora, pone el cronómetro a cero, apunta "Simulación iniciada" y pasa a `new EnMarcha()`.
2. Elige la estrategia con `crearEstrategia(config)` y crea `numRecursos` recursos, llamados R1, R2…, todos con esa misma estrategia:

```java
private EstrategiaSincronizacion crearEstrategia(Config config) {
    if (!config.sincronizado()) {
        return new SinSync();
    } else if (config.modoEspera() == WaitMode.SLEEP) {
        return new EsperaSleep();
    } else {
        return new EsperaWait();
    }
}
```
3. Por cada productor: sortea su objetivo, prepara su lista de recursos (fijo o variable), lo guarda, crea su `Thread` con nombre, lo marca como **daemon** y lo arranca.
4. Lo mismo con los consumidores.
5. Arranca el **vigilante**.

**`parar()`** (lo llaman `EnMarcha` y `EnPausa`)

```java
cerrarTramo();
estado = new Reposo(Estado.DETENIDO);
bitacora.registrar(TipoSuceso.AVISO, "Simulación detenida");
for (Thread hilo : hilos) hilo.interrupt();
for (Thread hilo : hilos) {
    try { hilo.join(); }
    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
}
```

- Pone DETENIDO **antes** de interrumpir, para que el vigilante no ponga FINALIZADO.
- Si `join()` se interrumpe, no se "traga" la interrupción: se vuelve a marcar el hilo actual.

**`congelar()`** (lo llama `EnMarcha`) y **`continuar()`** (lo llama `EnPausa`): paran o reanudan el cronómetro, pasan a `EnPausa` o `EnMarcha`, lo apuntan en la bitácora y ponen o quitan el "cartel" a cada hilo.

**`setEstado(estado)`**: solo lo usa el vigilante para dejar la simulación en `new Reposo(FINALIZADO)`. Por eso no está en `IModel`.

**El cronómetro**: el tiempo se guarda por tramos. `acumuladoMs` suma los tramos ya cerrados y `inicioTramo` marca cuándo empezó el actual. Al pausar, detener o finalizar se cierra el tramo; al iniciar o reanudar se abre otro.

```java
@Override
public int getTiempoMs() {
    if (estado.getTipo() == Estado.EN_MARCHA) {
        return (int) (acumuladoMs + (System.currentTimeMillis() - inicioTramo));
    }
    return (int) acumuladoMs;     // en pausa o parado, el reloj no avanza
}
```

**`getResources()`, `getHilos()` y `getSucesos()`**: recorren los objetos reales y devuelven una lista nueva de "fotos".

### `EstadoSimulacion` y sus tres clases

```java
public interface EstadoSimulacion {
    void iniciar(Model model, Config config);
    void pausar(Model model);
    void detener(Model model);

    /** Qué valor del enum le corresponde, para que la vista lo pueda mostrar. */
    Estado getTipo();
}
```

```java
public class EnPausa implements EstadoSimulacion {
    @Override
    public void iniciar(Model model, Config config) {
        model.continuar();            // iniciar en pausa = reanudar
    }

    @Override
    public void pausar(Model model) { }   // ya está en pausa: no hace nada

    @Override
    public void detener(Model model) {
        model.parar();
    }

    @Override
    public Estado getTipo() {
        return Estado.EN_PAUSA;
    }
}
```

- Las órdenes reciben el `Model` porque es quien tiene los hilos y sabe ejecutarlas. El estado solo decide **si** se hace y **qué** se hace.
- Las órdenes que no tienen sentido en un estado son métodos **vacíos**: pulsar Pausa sin nada en marcha no hace nada, sin `if` en ningún sitio.
- Cada transición crea un objeto nuevo (`new EnMarcha()`, `new Reposo(...)`): los estados no guardan nada que cambie, así que no hay problema en tirarlos.
- **Qué se gana**: antes el `Presenter` preguntaba `if (estado == EN_PAUSA) reanudar(); else if (estado != EN_MARCHA) iniciar();` y `alPausar()` comprobaba que estuviera en marcha. Las reglas estaban fuera del modelo y repartidas. Ahora cada estado tiene las suyas juntas, y añadir un estado nuevo es una clase más.

### `Bitacora`, `Reloj` y `Suceso`

```java
public record Suceso(int tiempoMs, TipoSuceso tipoSuceso, String texto) { }
```

```java
public class Bitacora {
    private final List<Suceso> sucesos = new ArrayList<>();
    private final Reloj reloj;

    public synchronized void registrar(TipoSuceso tipo, String texto) {
        sucesos.add(new Suceso(reloj.getTiempoMs(), tipo, texto));
    }
    public synchronized List<Suceso> getSucesos() {
        return new ArrayList<>(sucesos);   // una copia: la vista no toca la lista real
    }
    public synchronized void limpiar() { sucesos.clear(); }
}
```

- **Escriben muchos hilos a la vez**: los trabajadores al acabar, los recursos al descuadrar y el EDT con las órdenes. Por eso los tres métodos son `synchronized` y la lista es un `ArrayList` normal protegido por el cerrojo de la bitácora.
- **`getSucesos()` devuelve una copia**: el hilo de refresco la recorre mientras otros hilos siguen añadiendo.
- **`Reloj`** es una interfaz con un solo método, `getTiempoMs()`, que implementa `Model`. La bitácora solo necesita la hora para sellar cada suceso: así no depende de todo el `Model`.
- `Suceso` y `TipoSuceso` están en `config` porque viajan hasta la vista, como `ResourceInfo` e `HiloInfo`.

### `IPresenter`

```java
public interface IPresenter {
    void alIniciar(Config config);
    void alPausar();
    void alDetener();
    Estado getEstado();
    int getStockTotal();
    int getTotalProducido();
    int getTotalConsumido();
    List<ResourceInfo> getResources();
    List<HiloInfo> getHilos();
    int getTiempoMs();
    List<Suceso> getSucesos();
}
```

- Los tres primeros los llama `View.actionPerformed` al pulsar los botones.
- El resto los llama el hilo de refresco de la vista.

### `Presenter`

El intermediario. Solo conoce `IView` e `IModel`.

```java
@Override
public void alIniciar(Config config) {
    String error = validar(config);
    if (error != null) {
        view.mostrarError(error);
        return;        // si hay error, no se sigue
    }
    model.iniciar(config);
    view.setAjustesEditables(false);
}

@Override
public void alPausar() {
    model.pausar();
}
```

- **Validar primero**: si hay error, se avisa y no se toca nada.
- **No pregunta el estado**: si iniciar, reanudar o no hacer nada lo decide el estado del modelo (patrón State). Lo mismo con pausar.
- **`alDetener()`** detiene el modelo y desbloquea los ajustes.

**`validar(c)`** comprueba los rangos que se usan:

| Comprobación | Cuándo |
| :--- | :--- |
| tiempo producir y consumir: mín ≤ máx | siempre |
| unidades a producir y consumir: mín ≤ máx | solo si no son ilimitadas |
| stock: mín **<** máx | solo con control de stock (si fueran iguales, nadie podría ni producir ni consumir) |

### `IView`

```java
public interface IView {
    void start();
    void mostrarError(String mensaje);
    void setAjustesEditables(boolean editables);
    void setPresenter(IPresenter presenter);
}
```

- `setPresenter` existe porque la vista y el presenter se necesitan mutuamente: se crea la vista sin presenter y se conectan después.

### `ControlPanel`

El panel de la izquierda, montado entero con **`GridBagLayout`**.

**Componentes**

- `JSpinner` con `SpinnerNumberModel(valor, mín, máx, paso)` para los números. Los recursos empiezan en 1 (para no dividir entre 0 en el `%`) y los tiempos permiten 0.
- `JRadioButton` + `ButtonGroup` para fijo / variable. El `ButtonGroup` no es visual: solo hace que se marque uno de los dos.
- `JCheckBox` para ilimitado, control de stock y sincronización.
- `JComboBox<WaitMode>` creado con `WaitMode.values()`.

**Métodos auxiliares**

- `addFila(texto, componente)`: etiqueta en la columna 0 y componente en la 1. Cada opción es una línea.
- `crearPar(izquierda, derecha)`: un panel con dos componentes. Se anida para tener tres en una fila (ilimitado + mín + máx).
- `addBotones()`: los tres botones en una fila que ocupa las dos columnas (`gridwidth = 2`).

**Métodos públicos**

- `getConfig()`: lee todos los controles **en el momento de pulsar Iniciar** y crea un `Config`.
- `setListener(listener)`: conecta el mismo listener a los botones y a los checkbox.
- `setAjustesEditables(editables)`: bloquea o desbloquea los ajustes (los botones no). Al desbloquear vuelve a llamar a `actualizarCampos()`.
- `actualizarCampos()`: desactiva lo que no aplica:

| Si… | Se desactivan… |
| :--- | :--- |
| Ilimitado (producir) marcado | el rango de producir |
| Ilimitado (consumir) marcado | el rango de consumir |
| Control de stock desmarcado | los límites de stock y el tipo de control |

### `DetailPanel` y sus piezas

El panel de la derecha, con `GridBagLayout`:

- Arriba, `JLabel` con el estado, el **cronómetro** (`mm:ss`), el stock total y los totales producido y consumido.
- Una **`TarjetaRecurso`** por recurso: nombre, stock esperado y una `JProgressBar` entre el mínimo y el máximo con el texto `stock/máximo`. Se pinta en verde, o en rojo si hay descuadre o está fuera de límites.
- Una **`TarjetaHilo`** por hilo: un "LED" (●) con el color de su actividad y el texto `nombre: unidades/objetivo` (sin `/objetivo` si es ilimitado) con el color de su rol, productor o consumidor.
- La **`Leyenda`** de los colores del LED.
- El **`PanelBitacora`** dentro de un `JScrollPane`: una línea por suceso, `mm:ss  texto`, con el color de su tipo.

Las tarjetas se crean la primera vez que hacen falta y después solo se actualizan. `PanelBitacora` solo añade las líneas nuevas; si recibe menos sucesos de los que ya tiene, es que la simulación se ha reiniciado y empieza de cero.

Los colores están todos en **`Tema`** (paquete `view.estilo`), una clase `final` con constructor privado que solo tiene constantes y que además instala el look and feel **Nimbus** con esos colores.

### `PaintTask`

La **tarea de pintado**. La crea el hilo de refresco y la ejecuta el EDT.

```java
@Override
public void run() {
    this.detailPanel.actualizar(estado, stockTotal, producido, consumido, tiempoMs, resources, hilos, sucesos);
    if (estado == Estado.FINALIZADO) {
        controlPanel.setAjustesEditables(true);
    }
}
```

- Es una clase y no una lambda porque el enunciado no permite lambdas.
- Recibe los datos ya leídos: solo pinta.
- Al finalizar nadie pulsa ningún botón, así que es aquí donde se desbloquean los ajustes.

### `View`

La ventana, el **hilo de refresco** y el **listener** de los botones. Implementa tres interfaces: `IView`, `Runnable` y `ActionListener`.

**El hilo de refresco**

```java
@Override
public void run() {
    try {
        while (true) {
            Thread.sleep(100);
            Estado estado = presenter.getEstado();
            SwingUtilities.invokeLater(new PaintTask(detailPanel, controlPanel, estado,
                    presenter.getStockTotal(), presenter.getTotalProducido(),
                    presenter.getTotalConsumido(), presenter.getTiempoMs(),
                    presenter.getResources(), presenter.getHilos(),
                    presenter.getSucesos()));
        }
    } catch (InterruptedException e) {
        System.out.println("El View se ha interrumpido");
    }
}
```

- `start()` monta el `JFrame` con `GridBagLayout` (control a la izquierda con su tamaño natural, datos a la derecha con todo el espacio sobrante), lo muestra y arranca este hilo como daemon.
- El hilo **no toca** los componentes: lee los datos y encarga el pintado al EDT con `invokeLater`.
- `mostrarError` usa `JOptionPane.showMessageDialog`.

**Los botones y checkbox**

`setPresenter` guarda el presenter y hace `controlPanel.setListener(this)`: la propia vista se registra como listener. Se distingue qué se ha pulsado con el **action command**:

```java
@Override
public void actionPerformed(ActionEvent e) {
    switch (e.getActionCommand()) {
        case "INICIAR": presenter.alIniciar(controlPanel.getConfig()); break;
        case "PAUSAR":  presenter.alPausar(); break;
        case "DETENER": presenter.alDetener(); break;
        case "CAMPOS":  controlPanel.actualizarCampos();
    }
}
```

- El `Config` se lee al pulsar, con los valores actuales de los controles.
- `CAMPOS` no pasa por el presenter: desactivar un spinner es lógica de la interfaz y no afecta al modelo.
- **`run()` y `actionPerformed()` están en la misma clase, pero los ejecutan hilos distintos**: `run()` el hilo de refresco y `actionPerformed()` el EDT.

### `Main`

```java
void main() {
    IModel model = new Model();
    IView view = new View();
    Presenter presenter = new Presenter(view, model);
    view.setPresenter(presenter);
    view.start();
}
```

- No es un hilo ni implementa `Runnable`: solo crea las tres piezas, las conecta y arranca la vista.
- Los productores y consumidores no arrancan aquí, sino al pulsar Iniciar.

---

## Pruebas

| # | Configuración | Resultado esperado |
| :--- | :--- | :--- |
| 1 | 2 productores, 2 consumidores, 1 recurso, límites 0–10, todo Sí | El stock no sale de 0–10 |
| 2 | 0 consumidores | El stock llega al máximo y los productores quedan ESPERANDO |
| 3 | 0 productores | Los consumidores quedan ESPERANDO con el stock en el mínimo |
| 4 | Control de stock No, más consumidores que productores | El stock se vuelve negativo: FUERA DE LÍMITES |
| 5 | Sincronización No, tiempos a 0, 5 productores y 5 consumidores | DESCUADRE entre el stock real y el esperado |
| 6 | Unidades limitadas que cuadren (p. ej. 10–10 en los dos) | Todos terminan y el estado pasa a FINALIZADO |
| 7 | Pausar y luego Iniciar | Los contadores y el cronómetro se congelan y después continúan; la bitácora apunta Pausa y Reanudada |
| 8 | Detener | Todos los hilos terminan y el estado pasa a DETENIDO |
| 9 | 3 productores fijos, 3 recursos, sin consumidores ni control | Cada recurso recibe solo lo de su productor |
| 10 | Un máximo menor que el mínimo | Mensaje de error y no se inicia nada |
| 11 | Pausar o Detener sin haber iniciado; Pausar dos veces | No pasa nada: el estado actual ignora la orden |
| 12 | Prueba 5 con la bitácora a la vista | Aparece `Descuadre en R1` en rojo, una sola vez |

**Ojo con la prueba 6:** con rangos aleatorios es casi imposible que cuadre. Si en un recurso fijo se producen 17 y su consumidor quiere 18, se queda ESPERANDO para siempre y la simulación nunca llega a FINALIZADO.
