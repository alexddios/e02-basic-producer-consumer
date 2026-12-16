package model.recurso;

import config.TipoSuceso;
import model.Bitacora;

/**
 * Recurso compartido (almacén) sobre el que trabajan productores y consumidores.
 * Es el único objeto que tocan varios hilos a la vez. Guarda el stock y los contadores,
 * y el candado (el monitor de este objeto) es el que usan las estrategias.
 * <p>
 * CÓMO se produce y se consume no lo decide él: lo hace la EstrategiaSincronizacion
 * que recibe al crearse (patrón Strategy):
 * - EsperaWait:  synchronized + wait()/notifyAll().
 * - EsperaSleep: espera activa: comprueba, y si no puede, duerme SIN el candado.
 * - SinSync:     sin protección, para provocar condiciones de carrera a propósito.
 * <p>
 * Los métodos sin "public" (hayHueco, anadir, leerStock...) son solo para las estrategias,
 * que están en este mismo paquete.
 */
public class Resource {
    // volatile: en modo sin sincronización otros hilos leen el stock sin candado,
    // y así ven siempre el último valor escrito (visibilidad, NO atomicidad).
    private volatile int stock;
    private final int minimo;
    private final int maximo;
    private final String nombre;
    private final boolean controlStock;

    // Contadores para calcular el stock esperado. Se modifican SIEMPRE con el
    // candado, incluso en modo sin sincronización, para que sean fiables.
    private int producidos;
    private int consumidos;

    private final Bitacora bitacora;
    private boolean descuadreAvisado;

    private final EstrategiaSincronizacion estrategia;


    public Resource(int minimo,
                    int maximo,
                    String nombre,
                    boolean controlStock,
                    EstrategiaSincronizacion estrategia, Bitacora bitacora) {
        this.maximo = maximo;
        this.minimo = minimo;
        this.stock = minimo;
        this.nombre = nombre;
        this.controlStock = controlStock;
        this.estrategia=estrategia;
        this.producidos = 0;
        this.consumidos = 0;
        this.bitacora = bitacora;
    }

    /**
     * Añade una unidad, delegando en la estrategia (que decide cómo esperar si no hay hueco).
     * NO es synchronized: si lo fuera, la estrategia Sleep dormiría con el candado
     * cogido y nadie podría consumir (bloqueo). Cada estrategia coge el candado cuando le toca.
     */
    public void producir() throws InterruptedException {
        estrategia.producir(this);
        comprobarDescuadre();
    }

    /**
     * Suma una producción con el candado, para que el stock esperado sea fiable.
     */
    synchronized void contarProduccion() {
        producidos++;
    }

    /**
     * Igual que producir(), pero retirando una unidad. Tampoco es synchronized por el mismo motivo.
     */
    public void consumir() throws InterruptedException {
        estrategia.consumir(this);
        comprobarDescuadre();
    }


    /**
     * Suma una consumición con el candado.
     */
    synchronized void contarConsumicion() {
        consumidos++;
    }


    public synchronized int getStock() {
        return stock;
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Stock que debería haber si no se hubiera perdido nada: mínimo + producidos - consumidos.
     * synchronized porque lee dos contadores que se modifican con el candado:
     * así se ven actualizados y no se mezcla un valor "de antes" con uno "de después".
     */
    public synchronized int getStockEsperado() {
        return minimo + producidos - consumidos;
    }

    /**
     * true si el stock real no coincide con el esperado (ha habido una condición de carrera).
     */
    public boolean hayDescuadre() {
        return getStockEsperado() != stock;
    }

    /**
     * true si el stock se ha salido de los límites (solo puede pasar sin control de stock).
     */
    public boolean fueraDeLimites() {
        return stock < minimo || stock > maximo;
    }

    public int getMinimo() {
        return minimo;
    }

    public int getMaximo() {
        return maximo;
    }

    // Preguntas: ¿se puede producir / consumir? (sin control de stock, siempre se puede)
    boolean hayHueco() {
        return !controlStock || stock < maximo;
    }

    boolean hayStock() {
        return !controlStock || stock > minimo;
    }

    // Cambian el stock y el contador. Las llama quien ya tiene el candado.
    void anadir() {
        stock++;
        producidos++;
    }

    void quitar() {
        stock--;
        consumidos++;
    }

    // Solo para SinSync: leer y escribir el stock sin candado
    int leerStock() {
        return stock;
    }

    void escribirStock(int valor) {
        stock = valor;
    }

    private synchronized void comprobarDescuadre(){
        if (hayDescuadre() && !descuadreAvisado){
            descuadreAvisado = true;
            bitacora.registrar(TipoSuceso.ERROR,String.format("Descuadre en %s",nombre));
        }
    }
}
