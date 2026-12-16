package view.panel;

import config.Estado;
import config.HiloInfo;
import config.ResourceInfo;
import config.Suceso;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel de la derecha: estado, totales y detalle de recursos e hilos.
 * actualizar() solo se llama desde el hilo de Swing, a través de PaintTask.
 */
public class DetailPanel extends JPanel {
    private final JLabel lblEstado;
    private final JLabel lblStockTotal;
    private final JLabel lblTotalProducido;
    private final JLabel lblTotalConsumido;
    private final JLabel lblTiempo;
    private final JPanel panelRecursos;
    private final List<TarjetaRecurso> tarjetasRecursos = new ArrayList<>();
    private final JPanel panelHilos;
    private final PanelBitacora panelBitacora;
    private final List<TarjetaHilo> tarjetasHilos = new ArrayList<>();

    public DetailPanel(){
        setBorder(BorderFactory.createTitledBorder("Panel de Detalles"));
        setLayout(new GridBagLayout());
        lblEstado = new JLabel();

        GridBagConstraints c = new GridBagConstraints();
        c.gridx =0;
        c.gridy = 0;
        c.weightx = 1;
        c.weighty = 0;
        c.anchor = GridBagConstraints.NORTHWEST;
        add(lblEstado,c);

        lblTiempo = new JLabel();
        c.gridy = 1;
        add(lblTiempo,c);

        lblStockTotal = new JLabel();
        c.gridy = 2;
        add(lblStockTotal,c);

        lblTotalProducido = new JLabel();
        c.gridy = 3;
        add(lblTotalProducido,c);

        lblTotalConsumido = new JLabel();
        c.gridy = 4;
        c.weighty = 0;
        add(lblTotalConsumido,c);

        panelRecursos = new JPanel(new GridLayout(0,2,8,4));
        c.gridy = 5;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(panelRecursos,c);

        panelHilos = new JPanel(new GridLayout(0,1));
        // Envoltorio: en NORTH las filas conservan su altura natural y no se estiran.
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.add(panelHilos, BorderLayout.NORTH);

        c.gridy = 6;
        add(new Leyenda(),c);

        JScrollPane jScrollPane = new JScrollPane(envoltorio);
        c.gridy = 7;
        c.fill = GridBagConstraints.BOTH;
        c.weighty =1;
        add(jScrollPane,c);

        panelBitacora = new PanelBitacora();
        // Envoltorio: en NORTH las filas conservan su altura natural y no se estiran.
        JPanel envoltorioBitacora = new JPanel(new BorderLayout());
        envoltorioBitacora.add(panelBitacora, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(envoltorioBitacora);
        c.gridy = 8;
        add(scrollPane,c);

    }
    public void actualizar(Estado estado,
                           int stockTotal,
                           int producido,
                           int consumido,
                           int tiempoMs,
                           List<ResourceInfo> resources,
                           List<HiloInfo> hilos,
                           List<Suceso> sucesos){
        this.lblEstado.setText(String.format("Estado: %s",estado));
        this.lblStockTotal.setText(String.format("Total: %d",stockTotal));
        this.lblTotalProducido.setText(String.format("Producido: %d",producido));
        this.lblTotalConsumido.setText(String.format("Consumido: %d",consumido));

        int segundos = tiempoMs/1000;
        this.lblTiempo.setText(String.format("Tiempo: %02d:%02d", segundos / 60, segundos % 60));

        if (tarjetasRecursos.size() != resources.size()) {
            panelRecursos.removeAll();
            tarjetasRecursos.clear();
            for (int i = 0; i < resources.size(); i++) {
                TarjetaRecurso nueva = new TarjetaRecurso();
                tarjetasRecursos.add(nueva);
                panelRecursos.add(nueva);
            }
            panelRecursos.revalidate();
            panelRecursos.repaint();
        }
        for (int i = 0; i < resources.size(); i++) {
            tarjetasRecursos.get(i).actualizar(resources.get(i));
        }

        if (tarjetasHilos.size() != hilos.size()) {
            panelHilos.removeAll();
            tarjetasHilos.clear();
            for (int i = 0; i < hilos.size(); i++) {
                TarjetaHilo nueva = new TarjetaHilo();
                tarjetasHilos.add(nueva);
                panelHilos.add(nueva);
            }
            panelHilos.revalidate();
            panelHilos.repaint();
        }
        for (int i = 0; i < hilos.size(); i++) {
            tarjetasHilos.get(i).actualizar(hilos.get(i));
        }
        panelBitacora.actualizar(sucesos);

    }
}
