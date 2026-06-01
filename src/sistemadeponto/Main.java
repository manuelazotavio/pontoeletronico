package sistemadeponto;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import sistemadeponto.gui.TelaLogin;

public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        SistemaPonto.getInstance();

        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}
