package model.hilos;

import model.recurso.Resource;

import java.util.List;

/** Trabajador que añade una unidad al recurso en cada vuelta. El bucle está en Trabajador. */
public class Producer extends Trabajador {
    public Producer(List<Resource> resources,int tiempoMin, int tiempoMax, int objetivo, String nombre) {
       super(resources, tiempoMin, tiempoMax, objetivo, nombre);
    }
    @Override
    protected void actuar(Resource r) throws InterruptedException {
        r.producir();
    }
}
