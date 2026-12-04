import java.sql.*;
import java.util.Scanner;

public class SwimApp {
    // Neon PostgreSQL connection details (pointing to the swimmingorg database)
    private static final String URL = "jdbc:postgresql://ep-billowing-meadow-bc99v4f8.c-16.us-east-1.aws.neon.tech/swimmingorg?sslmode=require";
    private static final String USER = "neondb_owner";
    private static final String PASSWORD = "npg_5GbyRftFp8sO";

    public static void main(String[] args) {
        System.out.println("Java JDBC PostgreSQL swimmingorg");

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to PostgreSQL database!");

            while (true) {
                printMenu();
                String choice = scanner.nextLine().trim();

                if (choice.equals("1")) {
                    runQuery1(conn);
                } else if (choice.equals("2")) {
                    runQuery2(conn);
                } else if (choice.equals("3")) {
                    runQuery3(conn);
                } else if (choice.equals("4")) {
                    System.out.println("Your result");
                    System.out.println("Exit");
                    break;
                } else {
                    System.out.println("Invalid choice. Please enter 1, 2, 3, or 4.\n");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printMenu() {
        System.out.println("\nPlease enter your choice:");
        System.out.println("1. Names and phones of all swimmers currently in level (of id) 3:");
        System.out.println("2. Name(s) of caretakers who are the primary (main) caretakers of at least two swimmers:");
        System.out.println("3. Names of all caretakers who have volunteered for the task 'Recording' but not the task 'Officiating':");
        System.out.println("4. quit");
        System.out.print(">");
    }

    private static void runQuery1(Connection conn) throws SQLException {
        String sql = "SELECT FName, LName, Phone FROM Swimmer WHERE CurrentLevelId = 3;";
        System.out.println("Your result");
        System.out.println("Names and phones of all swimmers currently in level (of id) 3:");
        System.out.println("fname | lname | phone");

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(
                    rs.getString("fname") + " | " +
                    rs.getString("lname") + " | " +
                    rs.getString("phone")
                );
            }
        }
    }

    private static void runQuery2(Connection conn) throws SQLException {
        String sql = "SELECT c.FName, c.Phone " +
                     "FROM Caretaker c " +
                     "JOIN Swimmer s ON c.CT_Id = s.Main_CT_Id " +
                     "GROUP BY c.CT_Id, c.FName, c.Phone " +
                     "HAVING COUNT(s.SwimmerId) >= 2;";
        System.out.println("Your result");
        System.out.println("Name(s) of caretakers who are the primary (main) caretakers of at least two swimmers:");
        System.out.println("fname | phone");

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(
                    rs.getString("fname") + " | " +
                    rs.getString("phone")
                );
            }
        }
    }

    private static void runQuery3(Connection conn) throws SQLException {
        String sql = "SELECT DISTINCT c.FName, c.LName " +
                     "FROM Caretaker c " +
                     "JOIN Commitment cm ON c.CT_Id = cm.CT_Id " +
                     "JOIN V_Task vt ON cm.VT_Id = vt.VT_Id " +
                     "WHERE vt.Name = 'Recording' " +
                     "EXCEPT " +
                     "SELECT DISTINCT c.FName, c.LName " +
                     "FROM Caretaker c " +
                     "JOIN Commitment cm ON c.CT_Id = cm.CT_Id " +
                     "JOIN V_Task vt ON cm.VT_Id = vt.VT_Id " +
                     "WHERE vt.Name = 'Officiating';";
        System.out.println("Your result");
        System.out.println("Names of all caretakers who have volunteered for the task 'Recording' but not the task 'Officiating':");
        System.out.println("fname | lname");

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(
                    rs.getString("fname") + " | " +
                    rs.getString("lname")
                );
            }
        }
    }
}
