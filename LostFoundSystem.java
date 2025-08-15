import java.sql.*;
import java.util.Scanner;

public class LostFoundSystem {

    // Database credentials
    static final String DB_URL = "jdbc:mysql://localhost:3306/LostFoundDatabase";
    static final String DB_USER = "root";
    static final String DB_PASS = "root123"; // Change if your MySQL password is different

    // Get DB Connection
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (ClassNotFoundException e) {
            System.out.println("JDBC Driver not found.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Connection failed! Check DB URL, username, or password.");
            e.printStackTrace();
        }
        return null;
    }

    // Add lost/found item
    public static void addItem(String itemName, String description, String status, String ownerName) {
        String sql = "INSERT INTO items (item_name, description, status, owner_name) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, itemName);
            stmt.setString(2, description);
            stmt.setString(3, status);
            stmt.setString(4, ownerName);
            stmt.executeUpdate();
            System.out.println("Item added successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding item.");
            e.printStackTrace();
        }
    }

    // View all items
    public static void viewItems() {
        String sql = "SELECT * FROM items";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Item: " + rs.getString("item_name"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("Owner: " + rs.getString("owner_name"));
                System.out.println("-----------------------------");
            }
        } catch (SQLException e) {
            System.out.println("Error viewing items.");
            e.printStackTrace();
        }
    }

    // Search item
    public static void searchItem(String keyword) {
        String sql = "SELECT * FROM items WHERE item_name LIKE ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Item: " + rs.getString("item_name"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("Owner: " + rs.getString("owner_name"));
                System.out.println("-----------------------------");
            }
        } catch (SQLException e) {
            System.out.println("Error searching item.");
            e.printStackTrace();
        }
    }

    // Delete item by ID
    public static void deleteItem(int id) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                System.out.println("Item deleted successfully.");
            } else {
                System.out.println("Item ID not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting item.");
            e.printStackTrace();
        }
    }

    // Main UI logic
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== Lost & Found Management System =====");
            System.out.println("1. Report Lost/Found Item");
            System.out.println("2. View All Items");
            System.out.println("3. Search Item by Name");
            System.out.println("4. Delete Item by ID");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // Clear newline

            switch (choice) {
                case 1:
                    System.out.print("Item Name: ");
                    String name = sc.nextLine();
                    System.out.print("Description: ");
                    String desc = sc.nextLine();
                    System.out.print("Status (Lost/Found): ");
                    String status = sc.nextLine();
                    System.out.print("Owner Name: ");
                    String owner = sc.nextLine();
                    addItem(name, desc, status, owner);
                    break;

                case 2:
                    viewItems();
                    break;

                case 3:
                    System.out.print("Enter item keyword: ");
                    String keyword = sc.nextLine();
                    searchItem(keyword);
                    break;

                case 4:
                    System.out.print("Enter item ID to delete: ");
                    int id = sc.nextInt();
                    deleteItem(id);
                    break;

                case 5:
                    System.out.println("Thank you for using Lost & Found System.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 5);

        sc.close();
    }
}
