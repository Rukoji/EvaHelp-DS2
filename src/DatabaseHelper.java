
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:" + System.getProperty("user.home") + "/EvaHelp_foods.db";


    // 1. Opens the connection to foods.db
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // 2. Creates the foods table automatically on startup
    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS foods ("
                   + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                   + "name TEXT NOT NULL, "
                   + "category TEXT NOT NULL, "
                   + "quantity INTEGER NOT NULL);";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Create Table Error: " + e.getMessage());
        }
    }

    // 3. Saves a new food item into foods.db
    public static void addFood(String name, String category, int quantity) {
        String sql = "INSERT INTO foods(name, category, quantity) VALUES(?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, category);
            pstmt.setInt(3, quantity);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Add Food Error: " + e.getMessage());
        }
    }

    // 4. Loads all saved rows so InventoryGUI can display them in the JTable
    public static List<Object[]> getAllFoods() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT id, name, category, quantity FROM foods";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getInt("quantity")
                });
            }
        } catch (SQLException e) {
            System.out.println("Load Foods Error: " + e.getMessage());
        }
        return rows;
    }

    // 5. Deletes a food item by its database ID
    public static void deleteFood(int id) {
        String sql = "DELETE FROM foods WHERE id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Delete Food Error: " + e.getMessage());
        }
    }
}
