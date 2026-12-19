package view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public final class Gaya {
    private Gaya() { }

    public static void pasang() {
        FontUIResource huruf = new FontUIResource(Tema.FONT);
        String[] kunciHuruf = {
            "Label.font", "Button.font", "ToggleButton.font", "RadioButton.font", "CheckBox.font",
            "ComboBox.font", "TextField.font", "PasswordField.font", "TextArea.font",
            "Spinner.font", "FormattedTextField.font", "Table.font", "List.font",
            "ToolTip.font", "ProgressBar.font", "OptionPane.messageFont", "OptionPane.buttonFont"
        };
        for (String kunci : kunciHuruf) {
            UIManager.put(kunci, huruf);
        }
        UIManager.put("TableHeader.font", new FontUIResource(Tema.FONT_TEBAL));

        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", Tema.TEKS);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("Spinner.background", Color.WHITE);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBarUI", "view.GulirTipis");
    }

    public static Image ikon() {
        return new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        }
}