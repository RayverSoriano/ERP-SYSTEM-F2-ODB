// InventorySalesPanel.java
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

public class InventorySalesPanel extends JPanel {
    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> productCombo;
    private JTextField quantityField;
    private JLabel stockLabel, priceLabel, productNameLabel, totalAmountLabel;
    private JLabel todaySalesLabel, totalRevenueLabel, transactionsLabel;
    private JLabel statusLabel;
    
    private final Color PRIMARY_COLOR = new Color(67, 97, 238);
    private final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private final Color WARNING_COLOR = new Color(245, 158, 11);
    private final Color DANGER_COLOR = new Color(239, 68, 68);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    public InventorySalesPanel() {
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
        
        JLabel titleLabel = new JLabel("Sales Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(31, 41, 55));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Summary Cards
        JPanel summaryPanel = createSummaryPanel();
        mainPanel.add(summaryPanel, BorderLayout.NORTH);
        
        // Sales Form
        JPanel formPanel = createSalesFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Sales History
        JPanel historyPanel = createHistoryPanel();
        mainPanel.add(historyPanel, BorderLayout.SOUTH);
        
        // Status label
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(107, 114, 128));
        
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setOpaque(false);
        statusPanel.add(statusLabel);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        loadProducts();
        refreshTable();
        updateSummaryCards();
    }
    
    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 15, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Today's Sales Card
        JPanel todayCard = createSummaryCard("📅 Today's Sales", "₱0", PRIMARY_COLOR);
        todaySalesLabel = (JLabel) ((JPanel) todayCard.getComponent(1)).getComponent(1);
        
        // Total Revenue Card
        JPanel revenueCard = createSummaryCard("💰 Total Revenue", "₱0", SUCCESS_COLOR);
        totalRevenueLabel = (JLabel) ((JPanel) revenueCard.getComponent(1)).getComponent(1);
        
        // Transactions Card
        JPanel transCard = createSummaryCard("📊 Transactions", "0", WARNING_COLOR);
        transactionsLabel = (JLabel) ((JPanel) transCard.getComponent(1)).getComponent(1);
        
        panel.add(todayCard);
        panel.add(revenueCard);
        panel.add(transCard);
        
        return panel;
    }
    
    private JPanel createSummaryCard(String title, String value, Color color) {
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
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(new Color(107, 114, 128));
        contentPanel.add(titleLabel);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(color);
        contentPanel.add(valueLabel);
        
        card.add(contentPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createSalesFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        JLabel formTitle = new JLabel("💰 Record New Sale");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(PRIMARY_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(formTitle, gbc);
        
        // Product selection
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Select Product:"), gbc);
        gbc.gridx = 1;
        productCombo = new JComboBox<>();
        productCombo.setPreferredSize(new Dimension(250, 35));
        productCombo.addActionListener(e -> updateProductDetails());
        panel.add(productCombo, gbc);
        
        // Product details
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Product Details:"), gbc);
        
        JPanel detailsPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        detailsPanel.setBackground(new Color(249, 250, 251));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        productNameLabel = new JLabel("Product: -");
        stockLabel = new JLabel("Stock: -");
        priceLabel = new JLabel("Price: -");
        
        detailsPanel.add(productNameLabel);
        detailsPanel.add(stockLabel);
        detailsPanel.add(priceLabel);
        
        gbc.gridx = 1;
        panel.add(detailsPanel, gbc);
        
        // Quantity
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        quantityField = new JTextField();
        quantityField.setPreferredSize(new Dimension(150, 35));
        quantityField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateTotalAmount();
            }
        });
        panel.add(quantityField, gbc);
        
        // Total amount
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Total Amount:"), gbc);
        gbc.gridx = 1;
        totalAmountLabel = new JLabel("₱0.00");
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalAmountLabel.setForeground(SUCCESS_COLOR);
        panel.add(totalAmountLabel, gbc);
        
        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton recordBtn = createStyledButton("✅ RECORD SALE", SUCCESS_COLOR);
        JButton clearBtn = createStyledButton("🗑️ CLEAR", DANGER_COLOR);
        
        recordBtn.addActionListener(e -> recordSale());
        clearBtn.addActionListener(e -> clearForm());
        
        buttonPanel.add(recordBtn);
        buttonPanel.add(clearBtn);
        panel.add(buttonPanel, gbc);
        
        return panel;
    }
    
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel historyLabel = new JLabel("Sales History");
        historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        historyLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(historyLabel, BorderLayout.NORTH);
        
        String[] columns = {"Sale ID", "Product", "Quantity", "Total Price", "Date & Time"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        salesTable = new JTable(tableModel);
        salesTable.setRowHeight(30);
        salesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JTableHeader header = salesTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(LIGHT_BG);
        
        JScrollPane scrollPane = new JScrollPane(salesTable);
        scrollPane.setPreferredSize(new Dimension(0, 200));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(140, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private void loadProducts() {
        productCombo.removeAllItems();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT id, product_name, stock, price FROM products WHERE stock > 0 ORDER BY product_name";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("product_name");
                int stock = rs.getInt("stock");
                double price = rs.getDouble("price");
                productCombo.addItem(id + "|" + name + "|" + stock + "|" + price);
            }
            
            if (productCombo.getItemCount() > 0) {
                updateProductDetails();
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading products: " + e.getMessage());
        }
    }
    
    private void updateProductDetails() {
        String selected = (String) productCombo.getSelectedItem();
        if (selected == null) return;
        
        try {
            String[] parts = selected.split("\\|");
            if (parts.length == 4) {
                String name = parts[1];
                int stock = Integer.parseInt(parts[2]);
                double price = Double.parseDouble(parts[3]);
                
                productNameLabel.setText("Product: " + name);
                stockLabel.setText("Stock: " + stock);
                priceLabel.setText(String.format("Price: ₱%.2f", price));
                
                if (stock <= 5) {
                    stockLabel.setForeground(DANGER_COLOR);
                } else if (stock <= 10) {
                    stockLabel.setForeground(WARNING_COLOR);
                } else {
                    stockLabel.setForeground(SUCCESS_COLOR);
                }
            }
        } catch (NumberFormatException e) {
            // Handle error
        }
    }
    
    private void updateTotalAmount() {
        String selected = (String) productCombo.getSelectedItem();
        if (selected == null) {
            totalAmountLabel.setText("₱0.00");
            return;
        }
        
        try {
            String[] parts = selected.split("\\|");
            if (parts.length == 4) {
                double price = Double.parseDouble(parts[3]);
                String qtyText = quantityField.getText().trim();
                if (!qtyText.isEmpty()) {
                    int quantity = Integer.parseInt(qtyText);
                    double total = price * quantity;
                    totalAmountLabel.setText(String.format("₱%.2f", total));
                } else {
                    totalAmountLabel.setText("₱0.00");
                }
            }
        } catch (NumberFormatException e) {
            totalAmountLabel.setText("₱0.00");
        }
    }
    
    private void recordSale() {
        String selected = (String) productCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No products available for sale!");
            return;
        }
        
        try {
            String[] parts = selected.split("\\|");
            if (parts.length != 4) {
                JOptionPane.showMessageDialog(this, "Invalid product selection!");
                return;
            }
            
            int productId = Integer.parseInt(parts[0]);
            String productName = parts[1];
            int availableStock = Integer.parseInt(parts[2]);
            double price = Double.parseDouble(parts[3]);
            
            String quantityText = quantityField.getText().trim();
            if (quantityText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter quantity!");
                return;
            }
            
            int quantity = Integer.parseInt(quantityText);
            
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than 0!");
                return;
            }
            
            if (quantity > availableStock) {
                JOptionPane.showMessageDialog(this, 
                    "Insufficient stock!\nAvailable: " + availableStock + "\nRequested: " + quantity);
                return;
            }
            
            double totalPrice = price * quantity;
            
            int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Confirm Sale:\nProduct: %s\nQuantity: %d\nTotal: ₱%.2f", 
                    productName, quantity, totalPrice),
                "Confirm Sale",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm != JOptionPane.YES_OPTION) return;
            
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                
                String saleQuery = "INSERT INTO sales (product_id, quantity, total_price) VALUES (?, ?, ?)";
                PreparedStatement saleStmt = conn.prepareStatement(saleQuery);
                saleStmt.setInt(1, productId);
                saleStmt.setInt(2, quantity);
                saleStmt.setDouble(3, totalPrice);
                saleStmt.executeUpdate();
                
                String updateQuery = "UPDATE products SET stock = stock - ? WHERE id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setInt(1, quantity);
                updateStmt.setInt(2, productId);
                updateStmt.executeUpdate();
                
                conn.commit();
                
                JOptionPane.showMessageDialog(this, "Sale recorded successfully!");
                clearForm();
                loadProducts();
                refreshTable();
                updateSummaryCards();
                statusLabel.setText("Sale recorded: " + productName + " x" + quantity);
                
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for quantity!");
        }
    }
    
    private void clearForm() {
        quantityField.setText("");
        totalAmountLabel.setText("₱0.00");
        if (productCombo.getItemCount() > 0) {
            productCombo.setSelectedIndex(0);
        }
    }
    
    public void refreshTable() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT s.id, p.product_name, s.quantity, s.total_price, s.date " +
                          "FROM sales s JOIN products p ON s.product_id = p.id " +
                          "ORDER BY s.date DESC LIMIT 50";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    String.format("₱%.2f", rs.getDouble("total_price")),
                    rs.getTimestamp("date")
                };
                tableModel.addRow(row);
            }
            statusLabel.setText("Loaded " + tableModel.getRowCount() + " sales records");
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }
    
    public void updateSummaryCards() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery("SELECT COALESCE(SUM(total_price), 0) FROM sales WHERE DATE(date) = CURDATE()");
            if (rs.next()) todaySalesLabel.setText(String.format("₱%.2f", rs.getDouble(1)));
            
            rs = stmt.executeQuery("SELECT COALESCE(SUM(total_price), 0) FROM sales");
            if (rs.next()) totalRevenueLabel.setText(String.format("₱%.2f", rs.getDouble(1)));
            
            rs = stmt.executeQuery("SELECT COUNT(*) FROM sales");
            if (rs.next()) transactionsLabel.setText(String.valueOf(rs.getInt(1)));
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
