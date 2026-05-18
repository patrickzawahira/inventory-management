import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;

public class InventoryDriver {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            // fallback to default
        }
        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog();
            login.setVisible(true);
            String role = login.getRole();
            if (role != null) {
                new MainFrame(role).setVisible(true);
            }
        });
    }
}