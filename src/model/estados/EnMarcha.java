package model.estados;

import config.Config;
import config.Estado;
import model.Model;

/** Simulación corriendo: se puede pausar o detener; iniciar no hace nada. */
public class EnMarcha implements EstadoSimulacion{

    @Override
    public void iniciar(Model model, Config config) {

    }

    @Override
    public void pausar(Model model) {
        model.congelar();
    }

    @Override
    public void detener(Model model) {
        model.parar();
    }

    @Override
    public Estado getTipo() {
        return Estado.EN_MARCHA;
    }
}
