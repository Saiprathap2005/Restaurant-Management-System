import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class App {

    private static final String URL = "jdbc:mysql://127.0.0.1:3306/restaurant_db";
    private static final String USER = "root";
    private static final String PASSWORD = "1234@";

    // 🔹 Common connection method (used by RestaurantApp)
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 🔹 Optional: Test DB connectivity
    public static void main(String[] args) {
        try (Connection con = getConnection()) {

            PreparedStatement ps =
                    con.prepareStatement("SELECT * FROM customers");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println(
                        "Customer ID: " + rs.getInt("customer_id") +
                        ", Name: " + rs.getString("name")
                );
            }

            System.out.println("Database connected successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

