// UserSession.java - Stores current user session information
public class UserSession {
    private static UserSession instance;
    private String username;
    private String role;
    private boolean isLoggedIn;
    
    private UserSession() {
        // Private constructor for singleton
    }
    
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }
    
    public void setUser(String username, String role) {
        this.username = username;
        this.role = role;
        this.isLoggedIn = true;
    }
    
    public void clearSession() {
        this.username = null;
        this.role = null;
        this.isLoggedIn = false;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getRole() {
        return role;
    }
    
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
    
    public boolean isAdmin() {
        return "admin".equals(role);
    }
    
    public boolean isHRManager() {
        return "hrmanager".equals(role);
    }
    
    public boolean isFinanceManager() {
        return "financemanager".equals(role);
    }
    
    public boolean isInventoryManager() {
        return "inventorymanager".equals(role);
    }
    
    public boolean isSalesManager() {
        return "salesmanager".equals(role);
    }
    
    public String getDisplayRole() {
        switch (role) {
            case "admin": return "Head Admin";
            case "hrmanager": return "HR Manager";
            case "financemanager": return "Finance Manager";
            case "inventorymanager": return "Inventory Manager";
            case "salesmanager": return "Sales Manager";
            default: return role;
        }
    }
}