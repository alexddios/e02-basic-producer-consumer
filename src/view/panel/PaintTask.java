package view.panel;

import config.Estado;
import config.HiloInfo;
import config.ResourceInfo;
import config.Suceso;

import java.util.List;

/**
 * Tarea de pintado. La crea el hilo de refresco de la Vista y se la pasa a
 * SwingUtilities.invokeLater(), que la mete en la cola del hilo de Swing (EDT).
 * Así los componentes solo los toca el EDT.
 * Es una clase y no una lambda porque el enunciado no permite lambdas.
 */
public class PaintTask implements Runnable{
    // Datos ya leídos por el hilo de refresco: la tarea solo los pinta.
    private final DetailPanel detailPanel;
    private final Estado estado;
    private final int stockTotal;
    private final int producido;
    private final int consumido;
    private final  int tiempoMs;
    private final List<ResourceInfo> resources;
    private final  List<HiloInfo> hilos;
    private final ControlPanel controlPanel;
    private final List<Suceso> sucesos;


    public PaintTask(DetailPanel detailPanel,
                     ControlPanel controlPanel,
                     Estado estado,
                     int stockTotal,
                     int producido,
                     int consumido,
                     int tiempoMs,
                     List<ResourceInfo> resources,
                     List<HiloInfo> hilos,
                     List<Suceso> sucesos){
        this.detailPanel = detailPanel;
        this.controlPanel = controlPanel;
        this.estado = estado;
        this.stockTotal = stockTotal;
        this.producido = producido;
        this.consumido=consumido;
        this.tiempoMs = tiempoMs;
        this.resources = resources;
        this.hilos = hilos;
        this.sucesos = sucesos;
    }

    /** Se ejecuta en el hilo de Swing (EDT). */
    @Override
    public void run() {
        this.detailPanel.actualizar(this.estado,stockTotal,producido,consumido,tiempoMs,resources,hilos,sucesos);
        // Al finalizar nadie pulsa ningún botón, así que es el refresco quien
        // se entera y vuelve a dejar editar los ajustes.
        if(estado == Estado.FINALIZADO){
            controlPanel.setAjustesEditables(true);
        }

    }
}
