package tikethub.gui;

import java.awt.event.ActionListener;
import javax.swing.JComboBox;

/** Helper: mengisi ulang JComboBox tanpa memicu ActionListener-nya berkali-kali. */
public final class ActionListenerGuard {

    private ActionListenerGuard() { }

    public static void tanpaEvent(JComboBox<?> combo, Runnable aksi) {
        ActionListener[] listeners = combo.getActionListeners();
        for (ActionListener l : listeners) combo.removeActionListener(l);
        try {
            aksi.run();
        } finally {
            for (ActionListener l : listeners) combo.addActionListener(l);
        }
    }
}
