// u2510164 AMIR PULATOV - Lab 11: BMI database with JDBC
// A menu-driven program that performs SELECT, INSERT, DELETE and UPDATE
// on the BMI table of the BMI_DB database.

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class U2510164_Lab11 {

    // ---------- connection settings (change the password to your own) ----------
    private static final String URL = "jdbc:mysql://localhost:3306/BMI_DB";
    private static final String USER = "root";
    private static final String PASSWORD = "YOUR_PASSWORD";

    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        // try-with-resources: the connection is closed automatically at the end
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connected to BMI_DB.");

            int choice;
            do {
                printMenu();
                choice = readInt("Choose an option (1-5): ");

                switch (choice) {
                    case 1: selectAll(conn);   break;
                    case 2: insertPerson(conn); break;
                    case 3: deletePerson(conn); break;
                    case 4: updatePerson(conn); break;
                    case 5: System.out.println("Goodbye!"); break;
                    default: System.out.println("Please choose a number from 1 to 5.");
                }
            } while (choice != 5);

        } catch (SQLException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
            System.out.println("Check that MySQL is running and that URL, USER and PASSWORD are correct.");
        }
    }

    // ---------- the menu ----------
    private static void printMenu() {
        System.out.println();
        System.out.println("========== BMI DATABASE ==========");
        System.out.println("1. SELECT  - Display all records");
        System.out.println("2. INSERT  - Add a new person");
        System.out.println("3. DELETE  - Delete a person by ID");
        System.out.println("4. UPDATE  - Update a person's name, weight or height");
        System.out.println("5. EXIT");
        System.out.println("==================================");
    }

    // ---------- 1. SELECT: display all records ----------
    private static void selectAll(Connection conn) {
        String sql = "SELECT PersonID, PersonName, Weight, Height FROM BMI ORDER BY PersonID";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {            // executeQuery: for SELECT

            System.out.printf("%-6s %-22s %10s %10s %8s%n", "ID", "Name", "Weight(kg)", "Height(cm)", "BMI");
            System.out.println("-------------------------------------------------------------");

            int count = 0;
            while (rs.next()) {                               // move to the next row
                int id = rs.getInt("PersonID");
                String name = rs.getString("PersonName");
                double weight = rs.getDouble("Weight");
                double height = rs.getDouble("Height");
                double bmi = weight / Math.pow(height / 100, 2);   // height in metres, squared

                System.out.printf("%-6d %-22s %10.2f %10.2f %8.1f%n", id, name, weight, height, bmi);
                count++;
            }
            if (count == 0) {
                System.out.println("The table is empty.");
            } else {
                System.out.println(count + " record(s) found.");
            }
        } catch (SQLException e) {
            System.out.println("Error reading records: " + e.getMessage());
        }
    }

    // ---------- 2. INSERT: add a new person ----------
    private static void insertPerson(Connection conn) {
        int id = readInt("Person ID: ");
        String name = readText("Name: ");
        double weight = readPositiveDouble("Weight (kg): ");
        double height = readPositiveDouble("Height (cm): ");

        // the ? placeholders are filled in safely by setXxx (no SQL injection)
        String sql = "INSERT INTO BMI (PersonID, PersonName, Weight, Height) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setDouble(3, weight);
            ps.setDouble(4, height);

            int rows = ps.executeUpdate();                    // executeUpdate: INSERT/UPDATE/DELETE
            System.out.println(rows + " record inserted.");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {                   // MySQL code for "duplicate key"
                System.out.println("A person with ID " + id + " already exists.");
            } else {
                System.out.println("Error inserting record: " + e.getMessage());
            }
        }
    }

    // ---------- 3. DELETE: remove a person by ID ----------
    private static void deletePerson(Connection conn) {
        int id = readInt("ID of the person to delete: ");
        String sql = "DELETE FROM BMI WHERE PersonID = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();                    // how many rows were deleted
            if (rows > 0) {
                System.out.println("Person with ID " + id + " deleted.");
            } else {
                System.out.println("No person with ID " + id + " was found.");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting record: " + e.getMessage());
        }
    }

    // ---------- 4. UPDATE: change name, weight or height ----------
    private static void updatePerson(Connection conn) {
        int id = readInt("ID of the person to update: ");

        System.out.println("What do you want to update?");
        System.out.println("  1. Name");
        System.out.println("  2. Weight");
        System.out.println("  3. Height");
        int field = readInt("Choose (1-3): ");

        String sql;
        try {
            int rows;
            if (field == 1) {
                sql = "UPDATE BMI SET PersonName = ? WHERE PersonID = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, readText("New name: "));
                    ps.setInt(2, id);
                    rows = ps.executeUpdate();
                }
            } else if (field == 2 || field == 3) {
                String column = (field == 2) ? "Weight" : "Height";   // fixed text, not user input
                sql = "UPDATE BMI SET " + column + " = ? WHERE PersonID = ?";
                String unit = (field == 2) ? "kg" : "cm";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setDouble(1, readPositiveDouble("New " + column.toLowerCase() + " (" + unit + "): "));
                    ps.setInt(2, id);
                    rows = ps.executeUpdate();
                }
            } else {
                System.out.println("Invalid choice. Nothing was updated.");
                return;
            }

            if (rows > 0) {
                System.out.println("Person with ID " + id + " updated.");
            } else {
                System.out.println("No person with ID " + id + " was found.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating record: " + e.getMessage());
        }
    }

    // ---------- input helpers: keep asking until the input is valid ----------
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value > 0) {
                    return value;
                }
                System.out.println("The value must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number, for example 72.5");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be empty.");
        }
    }
}
