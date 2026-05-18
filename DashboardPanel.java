import com.mongodb.client.MongoCollection;
import org.bson.Document;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.util.*;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;

public class DashboardPanel extends JPanel {

    // Stat card labels
    private JLabel lblTotalProducts = new JLabel("...", SwingConstants.CENTER);
    private JLabel lblTotalValue    = new JLabel("...", SwingConstants.CENTER);
    private JLabel lblLowStock      = new JLabel("...", SwingConstants.CENTER);

    // Chart panel
    private ChartPanel chartPanel;

    public DashboardPanel() {
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        mainPanel.setBackground(new Color(30, 30, 40));

        // ── Header ──
        JLabel title = new JLabel("Inventory Manager", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(new Color(120, 200, 255));

        JLabel subtitle = new JLabel("Real-Time Analytics Dashboard", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(160, 160, 180));
        subtitle.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(title, BorderLayout.CENTER);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        // ── Stats row ──
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        statsRow.add(makeStatCard("Total Products",  lblTotalProducts, new Color(56, 132, 244)));
        statsRow.add(makeStatCard("Inventory Value", lblTotalValue,    new Color(46, 160, 67)));
        statsRow.add(makeStatCard("Low Stock Items", lblLowStock,      new Color(210, 100, 40)));

        JPanel topSection = new JPanel(new BorderLayout(0, 0));
        topSection.setOpaque(false);
        topSection.add(headerPanel, BorderLayout.NORTH);
        topSection.add(statsRow, BorderLayout.SOUTH);

        // ── Analytics chart ──
        chartPanel = new ChartPanel();
        chartPanel.setPreferredSize(new Dimension(0, 220));

        JPanel centerSection = new JPanel(new BorderLayout(0, 12));
        centerSection.setOpaque(false);

        JLabel chartHeader = new JLabel("Category Breakdown", SwingConstants.LEFT);
        chartHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        chartHeader.setForeground(new Color(200, 200, 220));
        chartHeader.setBorder(BorderFactory.createEmptyBorder(8, 4, 0, 0));

        centerSection.add(chartHeader, BorderLayout.NORTH);
        centerSection.add(chartPanel, BorderLayout.CENTER);

        // ── Export button ──
        JButton btnExport = new JButton("Export Database to JSON");
        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnExport.setForeground(Color.WHITE);
        btnExport.setBackground(new Color(46, 160, 67));
        btnExport.setFocusPainted(false);
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.setBorder(BorderFactory.createEmptyBorder(12, 36, 12, 36));
        btnExport.addActionListener(e -> exportDatabaseToJson());

        JPanel exportWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        exportWrap.setOpaque(false);
        exportWrap.add(btnExport);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(centerSection, BorderLayout.CENTER);
        mainPanel.add(exportWrap, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Load analytics in background
        refreshAnalytics();
    }

    private JPanel makeStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(new Color(38, 38, 52));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent.darker(), 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLbl.setForeground(new Color(160, 160, 180));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accent);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void refreshAnalytics() {
        new SwingWorker<Map<String, Object>, Void>() {
            @Override
            protected Map<String, Object> doInBackground() {
                Map<String, Object> data = new LinkedHashMap<>();
                try {
                    MongoCollection<Document> col = DatabaseConnection.getCollection();
                    long totalProducts = 0;
                    double totalValue  = 0;
                    int lowStockCount  = 0;
                    Map<String, Integer> catMap = new LinkedHashMap<>();

                    for (Document doc : col.find()) {
                        totalProducts++;
                        int qty    = doc.getInteger("quantity", 0);
                        double price = doc.getDouble("price") != null ? doc.getDouble("price") : 0;
                        totalValue += price * qty;
                        if (qty > 0 && qty <= 5) lowStockCount++;
                        String cat = doc.getString("category");
                        if (cat != null) catMap.merge(cat, 1, Integer::sum);
                    }
                    data.put("total", totalProducts);
                    data.put("value", totalValue);
                    data.put("low", lowStockCount);
                    data.put("cats", catMap);
                } catch (Exception ex) {
                    data.put("error", ex.getMessage());
                }
                return data;
            }

            @SuppressWarnings("unchecked")
            @Override
            protected void done() {
                try {
                    Map<String, Object> data = get();
                    if (data.containsKey("error")) {
                        lblTotalProducts.setText("ERR");
                        lblTotalValue.setText("ERR");
                        lblLowStock.setText("ERR");
                        return;
                    }
                    long total = (Long) data.get("total");
                    double val = (Double) data.get("value");
                    int low    = (Integer) data.get("low");
                    Map<String, Integer> cats = (Map<String, Integer>) data.get("cats");

                    lblTotalProducts.setText(String.valueOf(total));
                    lblTotalValue.setText("$" + String.format("%,.2f", val));
                    lblLowStock.setText(String.valueOf(low));

                    chartPanel.setData(cats);
                } catch (Exception ex) {
                    lblTotalProducts.setText("?");
                }
            }
        }.execute();
    }

    private void exportDatabaseToJson() {
        MongoCollection<Document> collection = DatabaseConnection.getCollection();
        List<Document> allResults = collection.find().into(new ArrayList<>());
        if (allResults.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Database is empty. Add products first!", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("inventory_export.json"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter fw = new FileWriter(fc.getSelectedFile())) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            List<Object> list = new ArrayList<>();
            for (Document doc : allResults) list.add(JsonParser.parseString(doc.toJson()));
            gson.toJson(list, fw);
            JOptionPane.showMessageDialog(this,
                    "Exported " + allResults.size() + " product(s) to:\n" + fc.getSelectedFile().getAbsolutePath(),
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Inner class: horizontal bar chart ──
    static class ChartPanel extends JPanel {
        private Map<String, Integer> data = new LinkedHashMap<>();

        // Category accent colors matching the UI palette
        private static final Color[] BAR_COLORS = {
            new Color(56, 132, 244),
            new Color(46, 160, 67),
            new Color(210, 100, 40),
            new Color(140, 90, 220),
            new Color(230, 170, 40),
            new Color(80, 190, 200),
            new Color(200, 80, 120)
        };

        public ChartPanel() {
            setBackground(new Color(24, 24, 34));
            setBorder(BorderFactory.createLineBorder(new Color(55, 55, 70)));
        }

        public void setData(Map<String, Integer> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.isEmpty()) {
                g.setColor(new Color(100, 100, 120));
                g.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                g.drawString("No data yet — add products to see analytics", 24, getHeight() / 2);
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int maxVal = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
            int padLeft = 190, padRight = 60, padTop = 16, barHeight = 24, gap = 12;

            int i = 0;
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int y = padTop + i * (barHeight + gap);
                Color c = BAR_COLORS[i % BAR_COLORS.length];

                // Category label
                g2.setColor(new Color(190, 190, 210));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString(entry.getKey(), 8, y + barHeight - 6);

                // Bar background
                g2.setColor(new Color(45, 45, 60));
                g2.fillRoundRect(padLeft, y, getWidth() - padLeft - padRight, barHeight, 6, 6);

                // Bar fill
                int barWidth = (int) ((double) entry.getValue() / maxVal * (getWidth() - padLeft - padRight));
                g2.setColor(c);
                g2.fillRoundRect(padLeft, y, barWidth, barHeight, 6, 6);

                // Count label on bar
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String countStr = entry.getValue() + " item" + (entry.getValue() == 1 ? "" : "s");
                g2.drawString(countStr, padLeft + barWidth + 6, y + barHeight - 6);

                i++;
            }
        }
    }
}
