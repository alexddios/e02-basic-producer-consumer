package model.hilos;

import model.recurso.Resource;

import java.util.List;

/** Trabajador que retira una unidad del recurso en cada vuelta. El bucle está en Trabajador. */
public class Consumer extends Trabajador {
    public Consumer(List<Resource> resources,int tiempoMin, int tiempoMax, int objetivo, String nombre) {
        super(resources, tiempoMin, tiempoMax, objetivo, nombre);
    }
    @Override
    protected void actuar(Resource r) throws InterruptedException {
        r.consumir();
    }
}
