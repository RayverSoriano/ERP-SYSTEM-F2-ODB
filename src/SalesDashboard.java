import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class SalesDashboard extends JPanel {
    private CardLayout cardLayout;
    private JPanel contentArea;
    private JPanel chartsPanel;
    private SalesOrdersPanel ordersPanel;
    private SalesAnalyticsPanel analyticsPanel;
    private SalesPromotionsPanel promotionsPanel;
    private JComboBox<String> periodFilterCombo;
    private JButton applyFilterBtn;
    private JButton resetFilterBtn;
    private String currentPeriodFilter = "All Time";
    
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(241, 196, 15);
    private final Color PURPLE_COLOR = new Color(155, 89, 182);
    private final Color DARK_COLOR = new Color(31, 41, 55);
    private final Color GRAY_COLOR = new Color(107, 114, 128);
    private final Color LIGHT_BG = new Color(249, 250, 251);
    
    private JLabel totalSalesValueLabel;
    private JLabel totalOrdersValueLabel;
    private JLabel avgOrderValueLabel;
    private JLabel activePromosValueLabel;
    
    public SalesDashboard() {
        setLayout(new BorderLayout());
        setBackground(LIGHT_BG);
        initComponents();
        refreshAll();
    }
    
    public void showPanel(String panelName) {
        if (cardLayout != null && contentArea != null) {
            cardLayout.show(contentArea, panelName);
            if (panelName.equals("dashboard")) {
                refreshCharts();
                refreshDashboardStats();
            } else if (panelName.equals("orders") && ordersPanel != null) {
                ordersPanel.refreshTable();
            } else if (panelName.equals("promotions") && promotionsPanel != null) {
                promotionsPanel.refreshTable();
            } else if (panelName.equals("analytics") && analyticsPanel != null) {
                analyticsPanel.refreshAnalytics();
            }
        }
    }
    
    public void refreshOrders() { 
        if (ordersPanel != null) ordersPanel.refreshTable(); 
        refreshDashboardStats();
    }
    
    public void refreshAnalytics() { 
        if (analyticsPanel != null) analyticsPanel.refreshAnalytics(); 
    }
    
    public void refreshPromotions() { 
        if (promotionsPanel != null) promotionsPanel.refreshTable(); 
        refreshDashboardStats();
    }
    
    public void refreshAll() { 
        refreshOrders(); 
        refreshAnalytics(); 
        refreshPromotions(); 
        refreshCharts(); 
        refreshDashboardStats(); 
    }
    
    public void refreshDashboardStats() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            
            rs = stmt.executeQuery("SELECT COALESCE(SUM(total_price), 0) FROM sales_orders");
            if (rs.next()) totalSalesValueLabel.setText(String.format("₱%,.2f", rs.getDouble(1)));
            rs.close();
            
            rs = stmt.executeQuery("SELECT COUNT(*) FROM sales_orders");
            if (rs.next()) totalOrdersValueLabel.setText(String.valueOf(rs.getInt(1)));
            rs.close();
            
            rs = stmt.executeQuery("SELECT COALESCE(AVG(total_price), 0) FROM sales_orders");
            if (rs.next()) avgOrderValueLabel.setText(String.format("₱%,.2f", rs.getDouble(1)));
            rs.close();
            
            rs = stmt.executeQuery("SELECT COUNT(*) FROM promotions WHERE status = 'Active'");
            if (rs.next()) activePromosValueLabel.setText(String.valueOf(rs.getInt(1)));
            
        } catch (SQLException e) {
            e.printStackTrace();
            totalSalesValueLabel.setText("₱0.00");
            totalOrdersValueLabel.setText("0");
            avgOrderValueLabel.setText("₱0.00");
            activePromosValueLabel.setText("0");
        } finally {
            try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); if (conn != null) DatabaseConnection.releaseConnection(conn); } catch (SQLException e) {}
        }
    }
    
    private String getDateConditionForPeriod(String period) {
        switch (period) {
            case "Last 3 Months":
                return "order_date >= CURRENT_DATE - INTERVAL '3 months'";
            case "Last 6 Months":
                return "order_date >= CURRENT_DATE - INTERVAL '6 months'";
            case "This Year":
                return "EXTRACT(YEAR FROM order_date) = EXTRACT(YEAR FROM CURRENT_DATE)";
            case "All Time":
                return "1=1";
            default:
                return "1=1";
        }
    }
    
    private JPanel createSalesTrendLineChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        System.out.println("=== Loading Sales Trend Chart ===");
        System.out.println("Current filter: " + currentPeriodFilter);
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            
            String dateCondition = getDateConditionForPeriod(currentPeriodFilter);
            
            // Query with date filtering based on selected period
            String query = "SELECT " +
                          "TO_CHAR(order_date, 'Mon YYYY') as month, " +
                          "COALESCE(SUM(total_price), 0) as total_sales, " +
                          "COUNT(*) as order_count " +
                          "FROM sales_orders " +
                          "WHERE order_date IS NOT NULL AND " + dateCondition + " " +
                          "GROUP BY TO_CHAR(order_date, 'Mon YYYY'), DATE_TRUNC('month', order_date) " +
                          "ORDER BY DATE_TRUNC('month', order_date) DESC " +
                          "LIMIT 12";
            
            System.out.println("Query: " + query);
            
            rs = stmt.executeQuery(query);
            
            boolean hasData = false;
            int rowCount = 0;
            
            java.util.ArrayList<String> months = new java.util.ArrayList<>();
            java.util.ArrayList<Double> sales = new java.util.ArrayList<>();
            
            while (rs.next()) {
                hasData = true;
                rowCount++;
                String month = rs.getString("month");
                double totalSales = rs.getDouble("total_sales");
                int orderCount = rs.getInt("order_count");
                
                System.out.println("Found: Month=" + month + ", Sales=₱" + totalSales + ", Orders=" + orderCount);
                
                months.add(month);
                sales.add(totalSales);
            }
            
            if (!hasData) {
                System.out.println("WARNING: No sales data found for period: " + currentPeriodFilter);
                dataset.addValue(0, "Sales", "No Data");
            } else {
                // Add in chronological order (reverse)
                for (int i = months.size() - 1; i >= 0; i--) {
                    dataset.addValue(sales.get(i), "Sales", months.get(i));
                }
                System.out.println("Added " + months.size() + " months to chart");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error: " + e.getMessage());
            dataset.addValue(0, "Sales", "Error: " + e.getMessage());
        } finally {
            try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); if (conn != null) DatabaseConnection.releaseConnection(conn); } catch (SQLException e) {}
        }
        
        String filterInfo = " (" + currentPeriodFilter + ")";
        
        JFreeChart chart = ChartFactory.createLineChart(
            "Monthly Sales Trend" + filterInfo, 
            "Month",
            "Sales Amount (₱)",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        org.jfree.chart.plot.CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setDomainGridlinePaint(new Color(200, 200, 200));
        plot.setRangeGridlinePaint(new Color(200, 200, 200));
        
        org.jfree.chart.axis.NumberAxis rangeAxis = (org.jfree.chart.axis.NumberAxis) plot.getRangeAxis();
        rangeAxis.setNumberFormatOverride(new java.text.DecimalFormat("₱#,##0.00"));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 300));
        chartPanel.setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Monthly Sales Trend" + filterInfo,
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createOrderStatusPieChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        System.out.println("=== Loading Order Status Chart ===");
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            String query = "SELECT order_status, COUNT(*) as count FROM sales_orders GROUP BY order_status";
            
            System.out.println("Query: " + query);
            
            rs = stmt.executeQuery(query);
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                String status = rs.getString("order_status");
                int count = rs.getInt("count");
                System.out.println("Status: " + status + " | Count: " + count);
                dataset.setValue(status + " (" + count + ")", count);
            }
            
            if (!hasData) {
                System.out.println("WARNING: No order status data found");
                dataset.setValue("No Orders", 1);
            } else {
                System.out.println("Total statuses found: " + dataset.getItemCount());
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error: " + e.getMessage());
            dataset.setValue("Error: " + e.getMessage(), 1);
        } finally {
            try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); if (conn != null) DatabaseConnection.releaseConnection(conn); } catch (SQLException e) {}
        }
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Order Status Distribution",
            dataset,
            true,
            true,
            false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 300));
        chartPanel.setBackground(Color.WHITE);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Order Status Distribution",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Segoe UI", Font.BOLD, 12)
        ));
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void refreshCharts() {
        if (chartsPanel == null) return;
        
        SwingUtilities.invokeLater(() -> {
            chartsPanel.removeAll();
            chartsPanel.add(createSalesTrendLineChart());
            chartsPanel.add(createOrderStatusPieChart());
            chartsPanel.revalidate();
            chartsPanel.repaint();
            System.out.println("=== Charts Refreshed with filter: " + currentPeriodFilter + " ===");
        });
    }
    
    private JPanel createChartFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setOpaque(false);
        
        JLabel filterLabel = new JLabel("Chart Filters:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(DARK_COLOR);
        panel.add(filterLabel);
        
        // Period filter dropdown
        String[] periods = {"All Time", "Last 3 Months", "Last 6 Months", "This Year"};
        periodFilterCombo = new JComboBox<>(periods);
        periodFilterCombo.setPreferredSize(new Dimension(130, 30));
        periodFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        panel.add(periodFilterCombo);
        
        // Apply button
        applyFilterBtn = new JButton("Apply");
        applyFilterBtn.setBackground(PRIMARY_COLOR);
        applyFilterBtn.setForeground(Color.WHITE);
        applyFilterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        applyFilterBtn.setFocusPainted(false);
        applyFilterBtn.setBorderPainted(false);
        applyFilterBtn.setPreferredSize(new Dimension(80, 30));
        applyFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyFilterBtn.addActionListener(e -> {
            currentPeriodFilter = (String) periodFilterCombo.getSelectedItem();
            refreshCharts();
            System.out.println("Filter applied: " + currentPeriodFilter);
        });
        panel.add(applyFilterBtn);
        
        // Reset button
        resetFilterBtn = new JButton("Reset");
        resetFilterBtn.setBackground(GRAY_COLOR);
        resetFilterBtn.setForeground(Color.WHITE);
        resetFilterBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        resetFilterBtn.setFocusPainted(false);
        resetFilterBtn.setBorderPainted(false);
        resetFilterBtn.setPreferredSize(new Dimension(80, 30));
        resetFilterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetFilterBtn.addActionListener(e -> {
            periodFilterCombo.setSelectedIndex(0); // All Time
            currentPeriodFilter = "All Time";
            refreshCharts();
            System.out.println("Filter reset to: All Time");
        });
        panel.add(resetFilterBtn);
        
        return panel;
    }
    
    private void initComponents() {
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(LIGHT_BG);
        
        ordersPanel = new SalesOrdersPanel();
        analyticsPanel = new SalesAnalyticsPanel();
        promotionsPanel = new SalesPromotionsPanel();
        ordersPanel.setParentDashboard(this);
        promotionsPanel.setParentDashboard(this);
        
        contentArea.add(createDashboardPanel(), "dashboard");
        contentArea.add(ordersPanel, "orders");
        contentArea.add(promotionsPanel, "promotions");
        contentArea.add(analyticsPanel, "analytics");
        
        add(contentArea, BorderLayout.CENTER);
        cardLayout.show(contentArea, "dashboard");
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Sales Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(DARK_COLOR);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(createChartFilterPanel(), BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JPanel totalSalesCard = createColoredStatCard("Total Sales", "", SUCCESS_COLOR);
        JPanel totalSalesContent = (JPanel) totalSalesCard.getComponent(1);
        totalSalesValueLabel = (JLabel) totalSalesContent.getComponent(1);
        statsPanel.add(totalSalesCard);
        
        JPanel totalOrdersCard = createColoredStatCard("Total Orders", "", PRIMARY_COLOR);
        JPanel totalOrdersContent = (JPanel) totalOrdersCard.getComponent(1);
        totalOrdersValueLabel = (JLabel) totalOrdersContent.getComponent(1);
        statsPanel.add(totalOrdersCard);
        
        JPanel avgOrderCard = createColoredStatCard("Avg Order", "", WARNING_COLOR);
        JPanel avgOrderContent = (JPanel) avgOrderCard.getComponent(1);
        avgOrderValueLabel = (JLabel) avgOrderContent.getComponent(1);
        statsPanel.add(avgOrderCard);
        
        JPanel activePromosCard = createColoredStatCard("Active Promos", "", PURPLE_COLOR);
        JPanel activePromosContent = (JPanel) activePromosCard.getComponent(1);
        activePromosValueLabel = (JLabel) activePromosContent.getComponent(1);
        statsPanel.add(activePromosCard);
        
        chartsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsPanel.setOpaque(false);
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        chartsPanel.setPreferredSize(new Dimension(0, 320));
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(chartsPanel, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);
        
        // Load charts after panel is visible
        SwingUtilities.invokeLater(() -> refreshCharts());
        
        return panel;
    }
    
    private JPanel createColoredStatCard(String title, String icon, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setForeground(Color.WHITE);
        card.add(iconLabel, BorderLayout.WEST);
        
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 3));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(new Color(255, 255, 255, 200));
        contentPanel.add(titleLabel);
        
        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(Color.WHITE);
        contentPanel.add(valueLabel);
        
        card.add(contentPanel, BorderLayout.CENTER);
        
        return card;
    }
}