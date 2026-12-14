package view.panel;

import view.estilo.Tema;

import javax.swing.*;
import java.awt.*;

/**
 * Explica qué significa el color del LED de cada hilo.
 * Los colores tienen que coincidir con los de TarjetaHilo.
 */
public class Leyenda extends JPanel {
    public Leyenda(){
        addEntrada("Trabajando", Tema.OK);
        addEntrada("Esperando", Tema.AVISO);
        addEntrada("Pausa", Tema.TEXTO_SUAVE);
        addEntrada("Acabado", Tema.ACENTO);
    }

    private void addEntrada(String texto, Color color){
        JLabel led = new JLabel("●");
        led.setForeground(color);
        add(led);
        add(new JLabel(texto));
    }
}
