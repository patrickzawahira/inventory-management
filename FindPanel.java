import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;

import org.bson.Document;
import org.bson.conversions.Bson;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FindPanel extends JPanel {

    private JTextField txtSearchTitle;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JLabel lblResultCount;
    private List<Document> currentResults;

    public FindPanel() {
JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        mainPanel.setBackground(new Color(30, 30, 40));

        // ── Header ──
        JLabel header = new JLabel("Search Products", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(56, 132, 244));

        // ── Search bar ──
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        searchPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("Product Name:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSearch.setForeground(new Color(190, 190, 210));

        txtSearchTitle = new JTextField(18);
        txtSearchTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnFind = new JButton("Search");
        btnFind.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnFind.setBackground(new Color(56, 132, 244));
        btnFind.setForeground(Color.WHITE);
        btnFind.setFocusPainted(false);
        btnFind.setCursor(new Cursor(Cursor.HAND_CURSOR));

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearchTitle);
        searchPanel.add(btnFind);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        // ── Results table ──
        String[] columns = {"Title", "Price ($)", "Quantity", "Category"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resultTable.setRowHeight(26);
        resultTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 80)),
                "Search Results", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), new Color(160, 160, 180)));

        // ── Bottom panel ──
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        lblResultCount = new JLabel("No search performed yet.", SwingConstants.LEFT);
        lblResultCount.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblResultCount.setForeground(new Color(130, 130, 150));

        bottomPanel.add(lblResultCount, BorderLayout.WEST);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        setLayout(new BorderLayout()); add(mainPanel, BorderLayout.CENTER);

        // ── Actions ──
        btnFind.addActionListener(e -> findDocuments());
        txtSearchTitle.addActionListener(e -> findDocuments()); // Enter key
    }

    private void findDocuments() {
        MongoCollection<Document> collection = DatabaseConnection.getCollection();
        String searchText = txtSearchTitle.getText().trim();

        Bson filter;
        if (searchText.isEmpty()) {
            filter = new Document(); // Match all
        } else {
            filter = Filters.regex("title", ".*" + searchText + ".*", "i");
        }

        currentResults = collection.find(filter).into(new ArrayList<>());

        tableModel.setRowCount(0); // Clear table
        if (currentResults.isEmpty()) {
            lblResultCount.setText("No items found.");
        } else {
            for (Document doc : currentResults) {
                tableModel.addRow(new Object[]{
                    doc.getString("title"),
                    String.format("%.2f", doc.getDouble("price") != null ? doc.getDouble("price") : 0.0),
                    doc.getInteger("quantity", 0),
                    doc.getString("category")
                });
            }
            lblResultCount.setText("Result(s) found: " + currentResults.size());
        }
    }

}
