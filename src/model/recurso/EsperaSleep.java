package model.recurso;

/**
 * Modo sleep (espera activa). Comprueba y modifica dentro de un bloque synchronized,
 * pero duerme FUERA de él: Thread.sleep() no suelta el candado, y si durmiera dentro,
 * ningún otro hilo podría entrar. No hace falta notifyAll(): aquí nadie está en wait().
 */
public class EsperaSleep implements EstrategiaSincronizacion {
    @Override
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

    @Override
    public void consumir(Resource r) throws InterruptedException {
        while (true) {
            synchronized (r) {
                if (r.hayStock()) {
                    r.quitar();
                    return;
                }
            }
            Thread.sleep(50);   // fuera del bloque
        }
    }
}
