# Productor-consumidor

Simulador del problema clásico del **productor-consumidor** en Java Swing con arquitectura **MVP**: varios hilos producen unidades de uno o varios recursos compartidos y otros las consumen. Desde la ventana se configura todo, se inicia, pausa y detiene la simulación, y se ve en tiempo real el stock de cada recurso y lo que hace cada hilo.

Práctica de la Unidad 1 (Ejercicio 2) de *Programación de Servicios y Procesos* (2º DAM). El enunciado está en [`ENUNCIADO.md`](ENUNCIADO.md).

## Qué se practica

- **Condición de carrera** y cómo evitarla con `synchronized`: se puede desactivar la sincronización para ver cómo el stock deja de cuadrar.
- Dos formas de esperar cuando no hay stock o no hay hueco: comprobando cada 50 ms con `sleep` o bloqueándose con `wait` / `notifyAll`.
- Control de stock con mínimo y máximo, recursos fijos o variables por hilo y objetivos por hilo.
- Terminar hilos con `interrupt()` y `join()`, hilos **daemon** y el **EDT** de Swing.
- Patrones de diseño: **Strategy** (cómo se sincroniza el recurso), **Template Method** (el bucle común de productores y consumidores) y **State** (qué hacen Iniciar, Pausar y Detener según el estado).
- Una **bitácora** que escriben muchos hilos a la vez y un cronómetro que se para en la pausa.

## Ejecutarlo

Necesita **JDK 25** o superior: `Main.java` usa un *main* de instancia (JEP 512).

- **IntelliJ IDEA**: File → Open, elegir esta carpeta y ejecutar `Main.java`.
- **Terminal**, desde esta carpeta:
  ```bash
  javac -encoding UTF-8 -d out $(find src -name '*.java')
  java -cp out Main
  ```

## Estructura

| Paquete | Qué contiene |
|---|---|
| `config` | `Config`, los enums `Estado`, `EstadoHilo`, `WaitMode` y `TipoSuceso`, y las «fotos» `ResourceInfo`, `HiloInfo` y `Suceso` que viajan a la vista |
| `model` | `Model`, `Watcher` (avisa cuando todos terminan), `Bitacora` y `Reloj` |
| `model.estados` | Patrón **State**: `EstadoSimulacion` con `Reposo`, `EnMarcha` y `EnPausa` |
| `model.hilos` | Patrón **Template Method**: `Trabajador` (el bucle de los hilos) con `Producer` y `Consumer` |
| `model.recurso` | `Resource` (el recurso compartido) y el patrón **Strategy** para sincronizarlo: `EstrategiaSincronizacion` con `EsperaWait`, `EsperaSleep` y `SinSync` |
| `presenter` | `Presenter` |
| `view` | `View` (ventana e hilo de refresco) |
| `view.panel` | `ControlPanel`, `DetailPanel`, `PaintTask`, las tarjetas de recurso e hilo, `Leyenda` y `PanelBitacora` |
| `view.estilo` | `Tema`: colores y look and feel Nimbus |

## Documentación

La documentación completa (conceptos, UML, hilos, recorrido por clases y pruebas) está en [`docs/U1 - E02 - Productor-Consumidor.md`](docs/U1%20-%20E02%20-%20Productor-Consumidor.md).

Se puede probar en el navegador en [alexddios.github.io/proyectos/productor-consumidor](https://alexddios.github.io/proyectos/productor-consumidor).

## Licencia

Código bajo licencia [MIT](LICENSE) © 2026 Álex De Dios.
