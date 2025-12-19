import java.sql.*;
import java.util.Scanner;

public class RestaurantApp {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
            System.out.println("""
1`                  RESTAURANT MANAGEMENT SYSTEM
                ================================
                1. View Menu
                2. Place Order
                3. Generate Bill
                4. Show Total Bills Generated
                5. Exit
                """);

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewMenu();
                    break;

                case 2:
                    placeOrder();
                    break;

                case 3:
                    generateBill();
                    break;

                case 4:
                    showBillCount();
                    break;

                case 5:
                    System.out.println("Thank you! System closed.");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void viewMenu() {
        try (Connection con = App.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM menu")) {

            System.out.println("\n--- MENU ---");
            while (rs.next()) {
                System.out.printf(
                        "%d. %s - Rs.%.2f%n",
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getDouble("price")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void placeOrder() {

        sc.nextLine(); 

        try (Connection con = App.getConnection()) {

            System.out.print("Customer Name: ");
            String name = sc.nextLine();

            System.out.print("Phone: ");
            String phone = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO customers(name, phone) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            int customerId = rs.getInt(1);

            ps = con.prepareStatement(
                    "INSERT INTO orders(customer_id) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, customerId);
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            rs.next();
            int orderId = rs.getInt(1);

            while (true) {
                System.out.print("Enter Item ID (0 to stop): ");
                int itemId = sc.nextInt();
                if (itemId == 0) break;

                System.out.print("Quantity: ");
                int qty = sc.nextInt();

                ps = con.prepareStatement(
                        "INSERT INTO order_items(order_id, item_id, quantity) VALUES (?, ?, ?)"
                );
                ps.setInt(1, orderId);
                ps.setInt(2, itemId);
                ps.setInt(3, qty);
                ps.executeUpdate();
            }

            System.out.println("Order placed successfully!");
            System.out.println("Order ID: " + orderId);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void generateBill() {

        System.out.print("Enter Order ID: ");
        int orderId = sc.nextInt();
        double total = 0;

        String sql = """
            SELECT m.item_name, m.price, oi.quantity
            FROM order_items oi
            JOIN menu m ON oi.item_id = m.item_id
            WHERE oi.order_id = ?
        """;

        try (Connection con = App.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- BILL ---");
            while (rs.next()) {
                double cost = rs.getDouble("price") * rs.getInt("quantity");
                total += cost;

                System.out.printf(
                        "%s x %d = Rs.%.2f%n",
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        cost
                );
            }

            System.out.println("------------------");
            System.out.printf("Total Amount: Rs.%.2f%n", total);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void showBillCount() {

        try (Connection con = App.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM orders")) {

            if (rs.next()) {
                System.out.println("Total Bills Generated: " + rs.getInt(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
