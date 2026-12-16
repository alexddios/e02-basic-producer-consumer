package view.panel;

import config.Suceso;
import view.estilo.Tema;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PanelBitacora extends JPanel {

    public PanelBitacora(){
        setLayout(new GridLayout(0,1));
    }

    public void actualizar(List<Suceso> sucesos){
        if (sucesos.size() < getComponentCount()) {
            removeAll();   // se ha reiniciado la simulación
        }
        for (int i = getComponentCount(); i < sucesos.size(); i++) {
            Suceso s = sucesos.get(i);
            JLabel etiqueta = new JLabel();
            int segundos = s.tiempoMs() / 1000;
            etiqueta.setText(String.format("%02d:%02d  %s", segundos/60, segundos % 60, s.texto()));
            switch (s.tipoSuceso()) {
                case INFO -> etiqueta.setForeground(Tema.ACENTO);
                case OK -> etiqueta.setForeground(Tema.OK);
                case AVISO -> etiqueta.setForeground(Tema.AVISO);
                case ERROR -> etiqueta.setForeground(Tema.ERROR);
            }
            add(etiqueta);
        }
        revalidate();
        repaint();
    }
}