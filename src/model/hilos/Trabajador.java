package model.hilos;

import config.EstadoHilo;
import config.TipoSuceso;
import model.Bitacora;
import model.recurso.Resource;

import java.util.List;
import java.util.Random;

/**
 * Base de los hilos que trabajan con los recursos (patrón Template Method).
 * Es la TAREA (Runnable); el Thread que la ejecuta lo crea Model.
 * run() fija los pasos de cada vuelta: esperar si está en pausa, trabajar (dormir un
 * tiempo aleatorio), elegir un recurso y actuar sobre él. Lo único que cambia entre
 * las clases hijas es actuar(): Producer produce y Consumer consume.
 */
public abstract class Trabajador implements Runnable{
    // Recursos con los que puede trabajar: uno solo en modo fijo, todos en modo variable.
    private final List<Resource> resources;
    private final int tiempoMin;
    private final int tiempoMax;
    private final Random random;
    // volatile: estas variables las cambia un hilo y las lee otro
    // (el propio trabajador, Model al pausar, la Vista al refrescar).
    private volatile int contador;
    private volatile boolean pausado;
    // Unidades que debe producir o consumir. Integer.MAX_VALUE significa ilimitado.
    private final int objetivo;
    private volatile EstadoHilo estadoHilo;
    private final String nombre;
    private final Bitacora bitacora;


    protected Trabajador(List<Resource> resources,int tiempoMin, int tiempoMax, int objetivo, String nombre, Bitacora bitacora) {
        this.resources = resources;
        random = new Random();
        this.tiempoMin = tiempoMin;
        this.tiempoMax = tiempoMax;
        this.contador=0;
        this.pausado = false;
        this.objetivo =objetivo;
        this.estadoHilo = EstadoHilo.PAUSA;
        this.nombre = nombre;
        this.bitacora = bitacora;
    }

    /** El método plantilla: es final para que ninguna hija cambie el orden de los pasos. */
    @Override
    public final void run() {
        try{
            // Bucle de trabajo: dura hasta alcanzar el objetivo o hasta que lo interrumpan.
            while (contador < objetivo){
                // Bucle de pausa: espera activa mientras el Model lo tenga en pausa.
                // Se mira al principio de cada vuelta, antes de empezar la siguiente unidad.
                while (pausado) {
                    this.estadoHilo = EstadoHilo.PAUSA;
                    Thread.sleep(50);

                }
                // Simula el tiempo que tarda en fabricar o usar la unidad.
                this.estadoHilo = EstadoHilo.TRABAJANDO;
                Thread.sleep(random.nextInt(tiempoMin,tiempoMax+1));
                // Puede quedarse esperando dentro de actuar() si el recurso está lleno (al producir) o vacío (al consumir).
                this.estadoHilo = EstadoHilo.ESPERANDO;

                // Se elige el recurso en CADA vuelta: en modo fijo la lista
                // tiene un solo elemento y siempre sale el mismo.
                Resource elegido = resources.get(random.nextInt(resources.size()));
                actuar(elegido);
                this.contador++;

            }
            // Ha llegado a su objetivo: termina por sí solo.
            this.estadoHilo = EstadoHilo.ACABADO;
            bitacora.registrar(TipoSuceso.OK,String.format("%s ha acabado",getNombre()));
        }catch (InterruptedException e){
            // interrupt() (botón Detener) despierta al hilo si está en sleep() o wait()
            // y lanza esta excepción: no es un error, es la señal para terminar.
            this.estadoHilo=EstadoHilo.ACABADO;
        }
    }
    /** El paso que cambia: qué se hace con el recurso elegido. Puede quedarse esperando. */
    protected abstract void actuar(Resource r) throws InterruptedException;
    public int getContador(){
        return contador;
    }

    /** Lo llama Model desde otro hilo; el trabajador lo verá en su bucle de pausa. */
    public void pausar(){
        this.pausado = true;
    }
    public void reanudar(){
        this.pausado = false;
    }
    public EstadoHilo getEstadoHilo(){
        return estadoHilo;
    }
    public String getNombre(){
        return this.nombre;
    }

    /** Devuelve -1 si es ilimitado, para que la Vista no muestre Integer.MAX_VALUE. */
    public int getObjetivo() {
        return objetivo == Integer.MAX_VALUE ? -1 : objetivo ;
    }
}
