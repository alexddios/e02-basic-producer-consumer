package model.estados;

import config.Config;
import config.Estado;
import model.Model;

/**
 * Estado de la simulación (patrón State). Model guarda uno y le pasa cada orden;
 * cada implementación decide si hace algo y cuál es el siguiente paso.
 * Las órdenes reciben el Model porque es quien tiene los hilos y sabe ejecutarlas.
 */
public interface EstadoSimulacion {
    void iniciar(Model model, Config config);
    void pausar(Model model);
    void detener(Model model);

    /** Qué valor del enum le corresponde, para que la vista lo pueda mostrar. */
    Estado getTipo();
}