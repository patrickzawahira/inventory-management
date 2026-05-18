import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame(String role) {
        setTitle("Inventory Management System");
        setSize(960, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(new Color(40, 40, 50));
        tabbedPane.setForeground(new Color(220, 220, 220));

        tabbedPane.addTab("Dashboard", new DashboardPanel());
        tabbedPane.addTab("Add Product", new InsertPanel());
        tabbedPane.addTab("Find Product", new FindPanel());
        tabbedPane.addTab("View All", new ViewAllPanel(role));

        // Viewer role: disable Add Product tab
        if ("VIEWER".equals(role)) {
            tabbedPane.setEnabledAt(1, false);
            tabbedPane.setToolTipTextAt(1, "Viewer role: Add/Edit access is restricted");
        }

        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(20, 20, 30));
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        JLabel appLabel = new JLabel("Electronics Inventory v2.0");
        appLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        appLabel.setForeground(new Color(100, 100, 120));

        JLabel roleLabel = new JLabel("Logged in as: " + role + "  ");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleLabel.setForeground("ADMIN".equals(role) ? new Color(80, 200, 120) : new Color(230, 170, 60));

        statusBar.add(appLabel, BorderLayout.WEST);
        statusBar.add(roleLabel, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(30, 30, 40));
        wrapper.add(tabbedPane, BorderLayout.CENTER);
        wrapper.add(statusBar, BorderLayout.SOUTH);

        setContentPane(wrapper);
    }
}