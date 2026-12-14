package view.panel;

import config.HiloInfo;
import view.estilo.Tema;

import javax.swing.*;

public class TarjetaHilo extends JPanel {
    private final JLabel led;
    private final JLabel nombreUnidades;

    public TarjetaHilo(){
        this.led = new JLabel("●");
        this.nombreUnidades = new JLabel();
        add(led);
        add(nombreUnidades);
    }
    public void actualizar(HiloInfo h){
        switch (h.estadoHilo()){
            case TRABAJANDO -> led.setForeground(Tema.OK);
            case ESPERANDO -> led.setForeground(Tema.AVISO);
            case PAUSA -> led.setForeground(Tema.TEXTO_SUAVE);
            case ACABADO -> led.setForeground(Tema.ACENTO);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s: %d", h.nombre(), h.unidades()));
        // objetivo vale -1 cuando el hilo es ilimitado
        if (h.objetivo() != -1) {
            sb.append(String.format("/%d",h.objetivo()));
        }
        nombreUnidades.setText(sb.toString());
        // El LED indica el estado y el texto, el rol del hilo
        nombreUnidades.setForeground(h.productor() ? Tema.PRODUCTOR : Tema.CONSUMIDOR);
    }
}
