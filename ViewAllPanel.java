import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.conversions.Bson;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ViewAllPanel extends JPanel {

    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbCategory, cmbStock;
    private JLabel lblCount;
    private final String role;

    private static final String[] CATEGORIES = {
        "All Categories", "Smartphones", "Laptops & Computers",
        "Gaming Consoles", "PC Hardware", "Accessories & Peripherals", "Other Tech"
    };

    private static final String[] STOCK_LEVELS = {
        "All Stock Levels", "In Stock (> 5)", "Low Stock (1-5)", "Out of Stock (0)"
    };

    public ViewAllPanel(String role) {
        this.role = role;

        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        mainPanel.setBackground(new Color(30, 30, 40));

        // ── Header ──
        JLabel header = new JLabel("Complete Inventory", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(140, 90, 220));

        // Role hint
        if ("VIEWER".equals(role)) {
            JLabel viewerHint = new JLabel("(View-Only Mode — double-click a row to see product details)", SwingConstants.CENTER);
            viewerHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            viewerHint.setForeground(new Color(230, 170, 60));
            JPanel headerWrap = new JPanel(new BorderLayout(0, 4));
            headerWrap.setOpaque(false);
            headerWrap.add(header, BorderLayout.NORTH);
            headerWrap.add(viewerHint, BorderLayout.SOUTH);
            header = (JLabel) headerWrap.getComponent(0); // re-assign just for code clarity
        }

        // ── Filter panel ──
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        filterPanel.setOpaque(false);

        cmbCategory = new JComboBox<>(CATEGORIES);
        cmbCategory.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbStock = new JComboBox<>(STOCK_LEVELS);
        cmbStock.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setBackground(new Color(140, 90, 220));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));

        filterPanel.add(makeLabel("Category:")); filterPanel.add(cmbCategory);
        filterPanel.add(Box.createHorizontalStrut(8));
        filterPanel.add(makeLabel("Stock:")); filterPanel.add(cmbStock);
        filterPanel.add(Box.createHorizontalStrut(8));
        filterPanel.add(btnRefresh);

        JPanel topPanel = new JPanel(new BorderLayout(0, 4));
        topPanel.setOpaque(false);
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.SOUTH);

        // ── Table ──
        String[] columns = {"Title", "Price ($)", "Quantity", "Category", "Barcode", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        inventoryTable = new JTable(tableModel);
        inventoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inventoryTable.setRowHeight(28);
        inventoryTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Color-code Status column (index 5)
        inventoryTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String s = v != null ? v.toString() : "";
                    if      (s.equals("Out of Stock")) c.setForeground(new Color(230, 70, 70));
                    else if (s.equals("Low Stock"))    c.setForeground(new Color(230, 170, 40));
                    else                               c.setForeground(new Color(60, 180, 80));
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 80)),
                "Products  [double-click to manage]",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), new Color(160, 160, 180)));

        inventoryTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2 && inventoryTable.getSelectedRow() != -1) {
                    String title = (String) tableModel.getValueAt(inventoryTable.getSelectedRow(), 0);
                    openProductDialog(title);
                }
            }
        });

        // ── Bottom ──
        lblCount = new JLabel("Loading...", SwingConstants.CENTER);
        lblCount.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblCount.setForeground(new Color(130, 130, 150));

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(lblCount, BorderLayout.SOUTH);
        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadData());
        cmbCategory.addActionListener(e -> loadData());
        cmbStock.addActionListener(e -> loadData());
        loadData();
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(190, 190, 210));
        return l;
    }

    private void loadData() {
        MongoCollection<Document> collection = DatabaseConnection.getCollection();
        List<Bson> filters = new ArrayList<>();

        String selCat = (String) cmbCategory.getSelectedItem();
        if (selCat != null && !selCat.equals("All Categories"))
            filters.add(Filters.eq("category", selCat));

        String selStock = (String) cmbStock.getSelectedItem();
        if (selStock != null) {
            switch (selStock) {
                case "In Stock (> 5)":    filters.add(Filters.gt("quantity", 5)); break;
                case "Low Stock (1-5)":   filters.add(Filters.and(Filters.gte("quantity", 1), Filters.lte("quantity", 5))); break;
                case "Out of Stock (0)":  filters.add(Filters.eq("quantity", 0)); break;
            }
        }

        Bson combinedFilter = filters.isEmpty() ? new Document() : Filters.and(filters);
        List<Document> results = collection.find(combinedFilter).into(new ArrayList<>());

        tableModel.setRowCount(0);
        for (Document doc : results) {
            int qty = doc.getInteger("quantity", 0);
            String status = qty == 0 ? "Out of Stock" : (qty <= 5 ? "Low Stock" : "In Stock");
            String barcode = doc.getString("barcode") != null ? doc.getString("barcode") : "";
            tableModel.addRow(new Object[]{
                doc.getString("title"),
                String.format("%.2f", doc.getDouble("price") != null ? doc.getDouble("price") : 0.0),
                qty,
                doc.getString("category"),
                barcode,
                status
            });
        }
        lblCount.setText("Showing " + results.size() + " product(s)");
    }

    private void openProductDialog(String title) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection();
        Document doc = collection.find(Filters.eq("title", title)).first();
        if (doc == null) return;

        double currentPrice = doc.getDouble("price") != null ? doc.getDouble("price") : 0.0;
        int    currentQty   = doc.getInteger("quantity", 0);
        String barcode      = doc.getString("barcode") != null ? doc.getString("barcode") : "";
        String description  = doc.getString("description") != null ? doc.getString("description") : "";

        if ("VIEWER".equals(role)) {
            // Read-only info dialog
            JPanel info = new JPanel(new GridLayout(0, 2, 8, 8));
            info.add(new JLabel("Title:")); info.add(new JLabel(title));
            info.add(new JLabel("Price:")); info.add(new JLabel("$" + String.format("%.2f", currentPrice)));
            info.add(new JLabel("Quantity:")); info.add(new JLabel(String.valueOf(currentQty)));
            info.add(new JLabel("Category:")); info.add(new JLabel(doc.getString("category")));
            info.add(new JLabel("Barcode:")); info.add(new JLabel(barcode.isEmpty() ? "N/A" : barcode));
            JLabel descLabel = new JLabel("<html><body style='width:180px'>" + (description.isEmpty() ? "N/A" : description) + "</body></html>");
            info.add(new JLabel("Description:")); info.add(descLabel);
            JOptionPane.showMessageDialog(this, info, "Product Info: " + title, JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // ADMIN: editable dialog
        JTextField txtPrice = new JTextField(String.valueOf(currentPrice), 12);
        JTextField txtQty   = new JTextField(String.valueOf(currentQty), 12);
        JTextField txtBc    = new JTextField(barcode, 12);
        JTextArea  txtDesc  = new JTextArea(description, 3, 20);
        txtDesc.setLineWrap(true); txtDesc.setWrapStyleWord(true);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(5, 5, 5, 5);

        g.gridx=0; g.gridy=0; panel.add(new JLabel("New Price ($):"), g);
        g.gridx=1; panel.add(txtPrice, g);
        g.gridx=0; g.gridy=1; panel.add(new JLabel("New Quantity:"), g);
        g.gridx=1; panel.add(txtQty, g);
        g.gridx=0; g.gridy=2; panel.add(new JLabel("Barcode:"), g);
        g.gridx=1; panel.add(txtBc, g);
        g.gridx=0; g.gridy=3; g.anchor=GridBagConstraints.NORTH; panel.add(new JLabel("Description:"), g);
        g.gridx=1; g.anchor=GridBagConstraints.CENTER; panel.add(new JScrollPane(txtDesc), g);

        Object[] options = {"Update", "Delete", "Cancel"};
        int result = JOptionPane.showOptionDialog(this, panel, "Manage: " + title,
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        if (result == 0) { // Update
            try {
                double np = Double.parseDouble(txtPrice.getText());
                int    nq = Integer.parseInt(txtQty.getText());
                Document update = new Document("$set",
                        new Document("price", np).append("quantity", nq)
                                .append("barcode", txtBc.getText().trim())
                                .append("description", txtDesc.getText().trim()));
                collection.updateOne(Filters.eq("title", title), update);
                JOptionPane.showMessageDialog(this, "Product updated!", "Update", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid number format!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (result == 1) { // Delete
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete '" + title + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                collection.deleteOne(Filters.eq("title", title));
                JOptionPane.showMessageDialog(this, "Product deleted.", "Delete", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            }
        }
    }
}
