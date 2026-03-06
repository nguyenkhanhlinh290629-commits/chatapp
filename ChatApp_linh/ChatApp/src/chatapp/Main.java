package chatapp;

import chatapp.ui.LoginForm;
import chatapp.ui.ServerAdminForm;
import javax.swing.*;

/**
 * Main - Điểm khởi chạy
 *
 * Chạy Client:  java -cp ... chatapp.Main
 * Chạy Server:  java -cp ... chatapp.Main --server
 */
public class Main {

    public static void main(String[] args) {
        // Set look and feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored2) {}
        }

        boolean isServer = args.length > 0 && "--server".equals(args[0]);

        SwingUtilities.invokeLater(() -> {
            if (isServer) {
                new ServerAdminForm().setVisible(true);
            } else {
                new LoginForm().setVisible(true);
            }
        });
    }
}
