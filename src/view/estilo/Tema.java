package view.estilo;

import javax.swing.*;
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

    public static void aplicarTema(){
        UIManager.put("Panel.background",FONDO);
        UIManager.put("Label.foreground",TEXTO_SUAVE);
        UIManager.put("Button.background",BOTON);
        UIManager.put("Button.foreground",TEXTO);
        UIManager.put("TextArea.background",PANEL);
        UIManager.put("TextArea.foreground",TEXTO);
        UIManager.put("Spinner.background",PANEL);
        UIManager.put("Spinner.foreground",TEXTO);
        UIManager.put("FormattedTextField.background",PANEL);
        UIManager.put("FormattedTextField.foreground",TEXTO);
        UIManager.put("ComboBox.background",PANEL);
        UIManager.put("ComboBox.foreground",TEXTO);
        UIManager.put("RadioButton.background",FONDO);
        UIManager.put("RadioButton.foreground",TEXTO);
        UIManager.put("CheckBox.background",FONDO);
        UIManager.put("CheckBox.foreground",TEXTO);
        UIManager.put("TitledBorder.titleColor",ACENTO);

        // Pulido: iconos de radio/check y flecha del desplegable
        UIManager.put("RadioButton.select",ACENTO);
        UIManager.put("RadioButton.shadow",TEXTO_SUAVE);
        UIManager.put("RadioButton.darkShadow",TEXTO);
        UIManager.put("RadioButton.light",PANEL);
        UIManager.put("RadioButton.highlight",BORDE);
        UIManager.put("CheckBox.select",ACENTO);
        UIManager.put("ComboBox.buttonBackground",TEXTO_SUAVE);
        UIManager.put("ComboBox.buttonShadow",BORDE);
        UIManager.put("ComboBox.buttonDarkShadow",ACENTO);
        UIManager.put("ComboBox.buttonHighlight",BORDE);
        UIManager.put("ComboBox.selectionBackground",ACENTO);
        UIManager.put("ComboBox.selectionForeground",FONDO);

        UIManager.put("ProgressBar.background",FONDO);
        UIManager.put("ProgressBar.selectionBackground",TEXTO_SUAVE);
        UIManager.put("ProgressBar.selectionForeground",PANEL);

    }
}
