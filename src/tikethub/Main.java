package tikethub;

import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import tikethub.gui.MainFrame;
import com.formdev.flatlaf.extras.FlatInspector;

public class Main {
    public static void main(String[] args) {
        
        // Enable FlatLaf Inspector (Ctrl+Shift+Alt+X)
        FlatInspector.install("ctrl shift alt X");

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            UIManager.put("ToggleButton.select", new java.awt.Color(0x6A1FA6));   // kursi dipilih = ungu
            FontUIResource f = new FontUIResource("SansSerif", Font.PLAIN, 13);
            for (String k : new String[]{"Label.font", "ComboBox.font", "TextField.font", "TabbedPane.font",
                    "Table.font", "OptionPane.messageFont", "OptionPane.buttonFont", "ToggleButton.font"}) {
                UIManager.put(k, f);
            }
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
