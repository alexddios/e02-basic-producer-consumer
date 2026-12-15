package model.recurso;

/**
 * Modo sin sincronización: provoca condiciones de carrera a propósito.
 * stock++ son tres pasos (leer, calcular, escribir); si dos hilos los intercalan,
 * uno pisa el resultado del otro y se pierde una unidad. No se puede usar wait() sin
 * el candado, así que la espera es con sleep. Solo el contador va protegido,
 * para poder calcular cuánto stock debería haber.
 */
public class SinSync implements EstrategiaSincronizacion {
    @Override
    public void producir(Resource r) throws InterruptedException {
        while (!r.hayHueco()){
            Thread.sleep(50);
        }
        int leido = r.leerStock();
        leido = leido +1;
        r.escribirStock(leido);
        r.contarProduccion();
    }

    @Override
    public void consumir(Resource r) throws InterruptedException {
        while (!r.hayStock()){
            Thread.sleep(50);
        }
        int leido = r.leerStock();
        leido = leido - 1;
        r.escribirStock(leido);
        r.contarConsumicion();
    }
}
