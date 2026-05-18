import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginDialog extends JDialog {
    private String role = null;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblError;

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";
    private static final String VIEWER_USER = "viewer";
    private static final String VIEWER_PASS = "view123";

    public LoginDialog() {
        super((JFrame) null, "Login — Inventory Manager", true);
        setSize(420, 380);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { System.exit(0); }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(30, 30, 40));

        // ── Header ──
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(20, 20, 30));
        header.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel titleLbl = new JLabel("Inventory Manager");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLbl.setForeground(new Color(120, 200, 255));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLbl = new JLabel("Electronics Store — Sign In");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLbl.setForeground(new Color(140, 140, 160));
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        subLbl.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        header.add(titleLbl);
        header.add(subLbl);

        // ── Form ──
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(30, 30, 40));
        form.setBorder(BorderFactory.createEmptyBorder(24, 40, 8, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 6, 7, 6);

        txtUsername = new JTextField(16);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword = new JPasswordField(16);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(makeLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(makeLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtPassword, gbc);

        lblError = new JLabel(" ", SwingConstants.CENTER);
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblError.setForeground(new Color(230, 80, 80));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(lblError, gbc);

        JLabel hint = new JLabel("<html><center><i>Admin: admin / admin123 &nbsp;|&nbsp; Viewer: viewer / view123</i></center></html>", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        hint.setForeground(new Color(90, 90, 110));
        gbc.gridy = 3;
        form.add(hint, gbc);

        // ── Button ──
        JButton btnLogin = new JButton("Sign In");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(70, 130, 220));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel btnPanel = new JPanel(new BorderLayout());
        btnPanel.setBackground(new Color(30, 30, 40));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(4, 40, 24, 40));
        btnPanel.add(btnLogin, BorderLayout.CENTER);

        ActionListener loginAction = e -> attemptLogin();
        btnLogin.addActionListener(loginAction);
        txtPassword.addActionListener(loginAction);
        txtUsername.addActionListener(e -> txtPassword.requestFocus());

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(190, 190, 210));
        return l;
    }

    private void attemptLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
            role = "ADMIN"; dispose();
        } else if (user.equals(VIEWER_USER) && pass.equals(VIEWER_PASS)) {
            role = "VIEWER"; dispose();
        } else {
            lblError.setText("Invalid username or password.");
            txtPassword.setText(""); txtPassword.requestFocus();
        }
    }

    public String getRole() { return role; }
}
