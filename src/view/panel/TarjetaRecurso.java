package view.panel;

import config.ResourceInfo;
import view.estilo.Tema;

import javax.swing.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;

public class TarjetaRecurso  extends JPanel {

    private final JLabel label;
    private final JProgressBar progressBar;

    public TarjetaRecurso(){
        setLayout(new GridLayout(0,1,0,2));   // nombre arriba y barra debajo
        label = new JLabel();
        progressBar = new JProgressBar();
        // Nimbus ignora setForeground en las barras, así que esta usa el dibujo básico de Swing
        progressBar.setUI(new BasicProgressBarUI());
        progressBar.setBackground(Tema.PANEL);
        progressBar.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        progressBar.setPreferredSize(new Dimension(150, 20));
        add(label);
        add(progressBar);
    }
    public void actualizar(ResourceInfo r){
        label.setText(String.format("%s Stock Esperado: %d",r.nombre(),r.stockEsperado()));
        progressBar.setMinimum(r.minimo());
        progressBar.setMaximum(r.maximo());
        progressBar.setValue(r.stock());

        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%d/%d",r.stock(),r.maximo()));
        if (r.descuadre() || r.fueraDeLimites()){
            progressBar.setForeground(Tema.ERROR);
        }else{
            progressBar.setForeground(Tema.OK);
        }
    }
}
