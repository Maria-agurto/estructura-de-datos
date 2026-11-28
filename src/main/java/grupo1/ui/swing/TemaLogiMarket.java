package grupo1.ui.swing;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.*;

public final class TemaLogiMarket {
    public static final Color PRINCIPAL = Color.decode("#254D43");
    public static final Color FONDO = Color.decode("#F5F7FA");
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color TEXTO = Color.decode("#25332F");
    public static final Color SECUNDARIO = Color.decode("#64748B");
    public static final Color BORDE = Color.decode("#DCE3E9");
    public static final Color EXITO = Color.decode("#27845B");
    public static final Color ERROR = Color.decode("#C44545");
    public static final Color ALERTA = Color.decode("#D49A38");
    public static final Color SELECCION = Color.decode("#E1EEE7");

    private TemaLogiMarket() {}

    public static void aplicar() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("Panel.background", FONDO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Component.borderColor", BORDE);
        UIManager.put("Component.focusColor", PRINCIPAL);
        UIManager.put("Component.focusedBorderColor", PRINCIPAL);
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("Button.background", SUPERFICIE);
        UIManager.put("Button.foreground", TEXTO);
        UIManager.put("Button.margin", new Insets(8, 14, 8, 14));
        UIManager.put("Button.default.background", PRINCIPAL);
        UIManager.put("Button.default.foreground", SUPERFICIE);
        UIManager.put("TextField.background", SUPERFICIE);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.margin", new Insets(7, 10, 7, 10));
        UIManager.put("ComboBox.background", SUPERFICIE);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("Table.background", SUPERFICIE);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.rowHeight", 40);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDE);
        UIManager.put("Table.selectionBackground", SELECCION);
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("Table.selectionInactiveBackground", SELECCION);
        UIManager.put("Table.selectionInactiveForeground", TEXTO);
        UIManager.put("Table.cellMargins", new Insets(4, 12, 4, 12));
        UIManager.put("TableHeader.background", Color.decode("#EAF0ED"));
        UIManager.put("TableHeader.foreground", TEXTO);
        UIManager.put("[style]Button.primary", "background: #254D43; foreground: #FFFFFF; borderColor: #254D43; hoverBackground: #356456; pressedBackground: #1D3D35");
        UIManager.put("[style]Button.danger", "foreground: #C44545; borderColor: #E8CACA; hoverBackground: #FBEAEA");
    }

    public static void botonPrincipal(JButton boton) {
        boton.putClientProperty("FlatLaf.styleClass", "primary");
    }

    public static void botonPeligro(JButton boton) {
        boton.putClientProperty("FlatLaf.styleClass", "danger");
    }

    public static void titulo(JLabel etiqueta) {
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD, 26f));
        etiqueta.setForeground(TEXTO);
    }

    public static void textoSecundario(JLabel etiqueta) {
        etiqueta.setForeground(SECUNDARIO);
    }
}
