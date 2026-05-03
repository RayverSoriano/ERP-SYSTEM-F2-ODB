import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // === NEON DATABASE CONNECTION DETAILS ===
    private static final String URL = "jdbc:postgresql://ep-silent-sound-ao5g4xui-pooler.c-2.ap-southeast-1.aws.neon.tech/neondb?user=neondb_owner&password=npg_VED6WjS7PCsH&sslmode=require&channelBinding=require";
    private static final String USERNAME = "neondb_owner";
    private static final String PASSWORD = "npg_VED6WjS7PCsH";
    
    static {
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            conn.setAutoCommit(true);
            System.out.println("✓ Connected to Neon PostgreSQL!");
            return conn;
        } catch (SQLException e) {
            System.err.println("✗ Connection failed: " + e.getMessage());
            throw e;
        }
    }
    
    // Add this method - it's missing but being called
    public static void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✓ Database connection successful!");
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Connection test failed: " + e.getMessage());
            if (e.getMessage().contains("password authentication failed")) {
                System.err.println("  → Check your database username and password!");
            }
            return false;
        }
    }
}