package view.panel;

import config.ResourceInfo;
import view.estilo.Tema;

import javax.swing.*;

public class TarjetaRecurso  extends JPanel {

    private final JLabel label;
    private final JProgressBar progressBar;

    public TarjetaRecurso(){
        label = new JLabel();
        progressBar = new JProgressBar();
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
