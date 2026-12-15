package model.recurso;

/**
 * Modo wait-notifyAll. synchronized hace que comprobar la condición y modificar el stock
 * sea atómico. Se usa while y no if: al despertar, otro hilo puede haber cambiado el stock
 * antes, así que hay que volver a comprobar.
 */
public class EsperaWait implements EstrategiaSincronizacion {

    @Override
    public void producir(Resource r) throws InterruptedException {
        synchronized (r) {              // el candado es el del recurso, no el de esta clase
            while (!r.hayHueco()) {
                r.wait();
            }
            r.anadir();
            r.notifyAll();
        }
    }

    @Override
    public void consumir(Resource r) throws InterruptedException {
        synchronized (r) {
            while (!r.hayStock()){
                r.wait();
            }
            r.quitar();
            r.notifyAll();
        }
    }
}