package view.estilo;

import javax.swing.*;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import java.awt.*;

// Colores de la interfaz en un solo sitio (tema "laboratorio")
public final class Tema{
    // Constructor privado: la clase solo tiene constantes y no se crean objetos
    private Tema(){}

    // Neutros, reutilizados del proyecto e01
    public static final Color FONDO = new Color(22, 23, 27);
    public static final Color PANEL = new Color(33, 35, 41);
    public static final Color BOTON = new Color(45, 48, 56);
    public static final Color BORDE = new Color(58, 61, 71);
    public static final Color TEXTO = new Color(236, 236, 239);
    public static final Color TEXTO_SUAVE = new Color(154, 157, 168);

    // Acento de laboratorio: cian "fósforo"
    public static final Color ACENTO = new Color(0, 229, 200);

    // Semáforo de estado
    public static final Color OK = new Color(70, 214, 120);
    public static final Color AVISO = new Color(255, 193, 59);
    public static final Color ERROR = new Color(255, 82, 82);

    // Un color por rol de hilo
    public static final Color PRODUCTOR = new Color(80, 170, 255);
    public static final Color CONSUMIDOR = new Color(214, 120, 255);

    // Activa Nimbus con los colores del tema. Hay que llamarlo antes de crear la vista.
    public static void aplicarTema(){
        // Colores base: Nimbus calcula el resto a partir de estos
        UIManager.put("control",FONDO);
        UIManager.put("nimbusBase",BOTON);
        UIManager.put("nimbusBlueGrey",BOTON);
        UIManager.put("nimbusLightBackground",PANEL);
        UIManager.put("text",TEXTO);
        UIManager.put("info",PANEL);
        UIManager.put("nimbusBorder",BORDE);
        UIManager.put("nimbusFocus",ACENTO);
        UIManager.put("nimbusSelectionBackground",ACENTO);
        UIManager.put("nimbusSelectedText",FONDO);
        UIManager.put("nimbusDisabledText",TEXTO_SUAVE);

        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            System.out.println("No se ha podido activar Nimbus: " + e.getMessage());
        }

        UIManager.put("TitledBorder.titleColor",ACENTO);
        // Al iniciar se bloquean los ajustes y Nimbus pinta esos campos en gris claro:
        // el texto tiene que ser oscuro para que se lea
        UIManager.getLookAndFeelDefaults().put("Spinner:Panel:\"Spinner.formattedTextField\"[Disabled].textForeground",FONDO);
        UIManager.getLookAndFeelDefaults().put("ComboBox:\"ComboBox.renderer\"[Disabled].textForeground",FONDO);
        // Texto de la barra de progreso, sobre la parte vacía y sobre la llena
        UIManager.put("ProgressBar.selectionBackground",TEXTO);
        UIManager.put("ProgressBar.selectionForeground",FONDO);
    }
}
