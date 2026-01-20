import ui.PersonelTakipGUI;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Swing GUI'yi thread-safe başlatmak için
        SwingUtilities.invokeLater(() -> {
            try {
                // Nimbus görünümünü kullan (isteğe bağlı)
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                // Varsayılan look and feel kullan
            }

            PersonelTakipGUI gui = new PersonelTakipGUI();
            gui.setVisible(true);
        });
    }
}