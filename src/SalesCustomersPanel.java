// SalesCustomersPanel.java
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.*;

public class SalesCustomersPanel extends JPanel {
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel totalCustomersLabel, totalSpentLabel, avgSpentLabel;
    
    private final Color PRIMARY_COLOR = new Color(67, 97, 238);
    private final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private final Color WARNING_COLOR = new Color(245, 158, 11);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    public SalesCustomersPanel() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BG);
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Customer Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(31, 41, 55));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Summary Cards
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JPanel totalCustomersCard = createCustomerCard("👥 Total Customers", "0", PRIMARY_COLOR);
        totalCustomersLabel = (JLabel) ((JPanel) totalCustomersCard.getComponent(1)).getComponent(1);
        
        JPanel totalSpentCard = createCustomerCard("💰 Total Spent", "₱0", SUCCESS_COLOR);
        totalSpentLabel = (JLabel) ((JPanel) totalSpentCard.getComponent(1)).getComponent(1);
        
        JPanel avgSpentCard = createCustomerCard("📊 Avg per Customer", "₱0", WARNING_COLOR);
        avgSpentLabel = (JLabel) ((JPanel) avgSpentCard.getComponent(1)).getComponent(1);
        
        summaryPanel.add(totalCustomersCard);
        summaryPanel.add(totalSpentCard);
        summaryPanel.add(avgSpentCard);
        
        mainPanel.add(summaryPanel, BorderLayout.NORTH);
        
        // Search Panel
        JPanel searchPanel = createSearchPanel();
        mainPanel.add(searchPanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"Customer Name", "Total Orders", "Total Spent", "Average Order", "Last Order Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        customerTable = new JTable(tableModel);
        customerTable.setRowHeight(35);
        customerTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        customerTable.setSelectionBackground(new Color(67, 97, 238, 50));
        
        JTableHeader header = customerTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(LIGHT_BG);
        header.setForeground(new Color(31, 41, 55));
        
        // Set column widths
        customerTable.getColumnModel().getColumn(0).setPreferredWidth(180);
        customerTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        customerTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        customerTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        customerTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        
        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Refresh button
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JButton refreshBtn = createStyledButton(" Refresh", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> refreshTable());
        actionPanel.add(refreshBtn);
        
        mainPanel.add(actionPanel, BorderLayout.SOUTH);
        
        // Status label
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(107, 114, 128));
        
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setOpaque(false);
        statusPanel.add(statusLabel);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        refreshTable();
    }
    
    private JPanel createCustomerCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel iconLabel = new JLabel(title.split(" ")[0]);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        card.add(iconLabel, BorderLayout.WEST);
        
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        
        JLabel titleLabel = new JLabel(title.substring(2));
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(107, 114, 128));
        contentPanel.add(titleLabel);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);
        contentPanel.add(valueLabel);
        
        card.add(contentPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JLabel searchLabel = new JLabel("Search Customer:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(searchLabel);
        
        JTextField searchField = new JTextField(20);
        panel.add(searchField);
        
        JButton searchBtn = createStyledButton("Search", PRIMARY_COLOR);
        searchBtn.addActionListener(e -> performSearch(searchField.getText()));
        panel.add(searchBtn);
        
        JButton resetBtn = createStyledButton("Reset", new Color(107, 114, 128));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
        panel.add(resetBtn);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    public void refreshTable() {
        tableModel.setRowCount(0);
        
        String query = "SELECT customer_name, " +
                       "COUNT(*) as total_orders, " +
                       "COALESCE(SUM(total_price), 0) as total_spent, " +
                       "COALESCE(AVG(total_price), 0) as avg_order, " +
                       "MAX(order_date) as last_order " +
                       "FROM sales_orders " +
                       "GROUP BY customer_name " +
                       "ORDER BY total_spent DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            double totalSpent = 0;
            int customerCount = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("customer_name"),
                    rs.getInt("total_orders"),
                    String.format("₱%,.2f", rs.getDouble("total_spent")),
                    String.format("₱%,.2f", rs.getDouble("avg_order")),
                    rs.getTimestamp("last_order")
                };
                tableModel.addRow(row);
                
                totalSpent += rs.getDouble("total_spent");
                customerCount++;
            }
            
            totalCustomersLabel.setText(String.valueOf(customerCount));
            totalSpentLabel.setText(String.format("₱%,.2f", totalSpent));
            if (customerCount > 0) {
                avgSpentLabel.setText(String.format("₱%,.2f", totalSpent / customerCount));
            } else {
                avgSpentLabel.setText("₱0.00");
            }
            
            statusLabel.setText("Loaded " + customerCount + " customers");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage());
        }
    }
    
    private void performSearch(String searchText) {
        if (searchText.trim().isEmpty()) {
            refreshTable();
            return;
        }
        
        tableModel.setRowCount(0);
        
        String query = "SELECT customer_name, " +
                       "COUNT(*) as total_orders, " +
                       "COALESCE(SUM(total_price), 0) as total_spent, " +
                       "COALESCE(AVG(total_price), 0) as avg_order, " +
                       "MAX(order_date) as last_order " +
                       "FROM sales_orders " +
                       "WHERE customer_name LIKE ? " +
                       "GROUP BY customer_name " +
                       "ORDER BY total_spent DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + searchText + "%");
            ResultSet rs = pstmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                Object[] row = {
                    rs.getString("customer_name"),
                    rs.getInt("total_orders"),
                    String.format("₱%,.2f", rs.getDouble("total_spent")),
                    String.format("₱%,.2f", rs.getDouble("avg_order")),
                    rs.getTimestamp("last_order")
                };
                tableModel.addRow(row);
                count++;
            }
            
            statusLabel.setText("Found " + count + " customer(s)");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching: " + e.getMessage());
        }
    }
}
