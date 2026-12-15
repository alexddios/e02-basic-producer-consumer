package model.recurso;

/**
 * Una forma de producir y consumir sobre un Resource (patrón Strategy).
 * Las implementaciones no guardan estado: todo está en el Resource que reciben,
 * así que una misma instancia se puede compartir entre todos los recursos e hilos.
 * Si necesitan candado, usan el del recurso: synchronized (r), r.wait(), r.notifyAll().
 */
public interface EstrategiaSincronizacion {
    /** Añade una unidad al recurso, esperando si hace falta. */
    void producir(Resource r) throws InterruptedException;

    /** Retira una unidad del recurso, esperando si hace falta. */
    void consumir(Resource r) throws InterruptedException;
}
