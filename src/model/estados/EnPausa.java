package model.estados;

import config.Config;
import config.Estado;
import model.Model;

/** Simulación en pausa: iniciar la reanuda y también se puede detener. */
public class EnPausa implements EstadoSimulacion{
    @Override
    public void iniciar(Model model, Config config) {
        model.continuar();
    }

    @Override
    public void pausar(Model model) {

    }

    @Override
    public void detener(Model model) {
        model.parar();
    }

    @Override
    public Estado getTipo() {
        return Estado.EN_PAUSA;
    }
}
