package model.estados;

import config.Config;
import config.Estado;
import model.Model;

/**
 * No hay simulación en curso: PARADO, DETENIDO o FINALIZADO.
 * Los tres se comportan igual: solo se puede iniciar.
 */
public class Reposo implements EstadoSimulacion {
    private final Estado tipo;

    public Reposo(Estado tipo) {
        this.tipo = tipo;
    }

    @Override
    public void iniciar(Model model, Config config) {
        model.arrancar(config);
    }

    @Override
    public void pausar(Model model) { }

    @Override
    public void detener(Model model) { }

    @Override
    public Estado getTipo() {
        return tipo;
    }
}