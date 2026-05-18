import com.mongodb.client.MongoCollection;
import org.bson.Document;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class InsertPanel extends JPanel {

    private JTextField txtTitle, txtPrice, txtQuantity, txtBarcode;
    private JTextArea txtDescription;
    private JComboBox<String> cmbCategory;

    private static final String[] CATEGORIES = {
        "Smartphones", "Laptops & Computers", "Gaming Consoles",
        "PC Hardware", "Accessories & Peripherals", "Other Tech"
    };

    public InsertPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        mainPanel.setBackground(new Color(30, 30, 40));

        // ── Header ──
        JLabel header = new JLabel("Add a New Product", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(46, 160, 67));

        // ── Form ──
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 80)),
                "Product Details", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), new Color(160, 160, 180)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 12, 7, 12);

        txtTitle    = new JTextField(18);
        txtPrice    = new JTextField(18);
        txtQuantity = new JTextField(18);
        txtBarcode  = new JTextField(18);
        txtDescription = new JTextArea(3, 18);
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);

        addRow(formPanel, gbc, 0, "Product Name: *", txtTitle);
        addRow(formPanel, gbc, 1, "Price ($): *", txtPrice);
        addRow(formPanel, gbc, 2, "Quantity: *", txtQuantity);
        addRow(formPanel, gbc, 3, "Barcode (optional):", txtBarcode);

        // Category row
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(makeLabel("Category:"), gbc);
        cmbCategory = new JComboBox<>(CATEGORIES);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cmbCategory, gbc);

        // Description row (multi-line)
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTH;
        formPanel.add(makeLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.anchor = GridBagConstraints.CENTER;
        JScrollPane descScroll = new JScrollPane(txtDescription);
        descScroll.setPreferredSize(new Dimension(200, 60));
        formPanel.add(descScroll, gbc);

        // ── Buttons ──
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnPanel.setOpaque(false);

        JButton btnInsert = new JButton("Insert Product");
        btnInsert.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnInsert.setBackground(new Color(46, 160, 67));
        btnInsert.setForeground(Color.WHITE);
        btnInsert.setFocusPainted(false);
        btnInsert.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnClear = new JButton("Clear Form");
        btnClear.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnClear.setFocusPainted(false);
        btnClear.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnInsert.addActionListener(e -> insertDocument());
        btnClear.addActionListener(e -> clearForm());

        btnPanel.add(btnInsert);
        btnPanel.add(btnClear);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(makeLabel(label), gbc);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(190, 190, 210));
        return l;
    }

    private void insertDocument() {
        String name     = txtTitle.getText().trim();
        String priceStr = txtPrice.getText().trim();
        String qtyStr   = txtQuantity.getText().trim();
        String barcode  = txtBarcode.getText().trim();
        String desc     = txtDescription.getText().trim();

        if (name.isEmpty()) { showError("Product name cannot be empty."); return; }

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Please enter a valid positive number for price."); return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Please enter a valid positive integer for quantity."); return;
        }

        try {
            MongoCollection<Document> collection = DatabaseConnection.getCollection();
            Document doc = new Document("title", name)
                    .append("price", price)
                    .append("quantity", quantity)
                    .append("category", (String) cmbCategory.getSelectedItem());
            if (!barcode.isEmpty()) doc.append("barcode", barcode);
            if (!desc.isEmpty())    doc.append("description", desc);

            collection.insertOne(doc);
            JOptionPane.showMessageDialog(this,
                    "Product \"" + name + "\" added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } catch (Exception ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void clearForm() {
        txtTitle.setText(""); txtPrice.setText(""); txtQuantity.setText("");
        txtBarcode.setText(""); txtDescription.setText("");
        cmbCategory.setSelectedIndex(0); txtTitle.requestFocus();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}
