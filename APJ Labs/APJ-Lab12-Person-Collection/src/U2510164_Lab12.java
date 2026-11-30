// u2510164 AMIR PULATOV - Lab 12: Menu-Driven Person Database (Java Collections Framework)
// A HashMap is used as the in-memory database: key = personId, value = Person object.

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

// ==================== Person ====================
class Person {
    // private attributes (encapsulation)
    private int personId;
    private String personName;
    private double weight;      // kilograms
    private double height;      // metres

    public Person(int personId, String personName, double weight, double height) {
        this.personId = personId;
        this.personName = personName;
        this.weight = weight;
        this.height = height;
    }

    // ---------- getters ----------
    public int getPersonId() { return personId; }
    public String getPersonName() { return personName; }
    public double getWeight() { return weight; }
    public double getHeight() { return height; }

    // ---------- setters ----------
    public void setPersonId(int personId) { this.personId = personId; }
    public void setPersonName(String personName) { this.personName = personName; }
    public void setWeight(double weight) { this.weight = weight; }
    public void setHeight(double height) { this.height = height; }

    // Bonus: BMI = weight / (height x height), height in metres
    public double calculateBMI() {
        return weight / (height * height);
    }

    // one neat line per person; Java calls this automatically in println(person)
    @Override
    public String toString() {
        return "ID: " + personId
                + " | Name: " + personName
                + " | Weight: " + weight + " kg"
                + " | Height: " + height + " m"
                + " | BMI: " + String.format("%.2f", calculateBMI());
    }
}

// ==================== Driver class ====================
public class U2510164_Lab12 {
    // the in-memory database: key = ID, value = Person
    private static Map<Integer, Person> people = new HashMap<>();
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1: addPerson(); break;
                case 2: deletePerson(); break;
                case 3: searchPerson(); break;
                case 4: displayAll(); break;
                case 5: System.out.println("Goodbye!"); break;
                default: System.out.println("Please choose a number from 1 to 5.");
            }
        } while (choice != 5);       // repeat until the user chooses Exit
    }

    // ---------- the menu ----------
    private static void printMenu() {
        System.out.println();
        System.out.println("===== PERSON DATABASE MENU =====");
        System.out.println("1. Add Person");
        System.out.println("2. Delete Person");
        System.out.println("3. Search Person");
        System.out.println("4. Display All Persons");
        System.out.println("5. Exit");
    }

    // ---------- 1. Add ----------
    private static void addPerson() {
        int id = readInt("Enter Person ID: ");
        if (id <= 0) {                                   // ID must be > 0
            System.out.println("ID must be greater than 0.");
            return;
        }
        if (people.containsKey(id)) {                    // reject a duplicate ID
            System.out.println("A person with ID " + id + " already exists.");
            return;
        }
        String name = readText("Enter Name: ");
        double weight = readPositiveDouble("Enter Weight (kg): ");
        double height = readPositiveDouble("Enter Height (m): ");

        people.put(id, new Person(id, name, weight, height));   // key = id, value = person
        System.out.println("Person added successfully.");
    }

    // ---------- 2. Delete ----------
    private static void deletePerson() {
        int id = readInt("Enter Person ID to delete: ");
        Person removed = people.remove(id);              // null if there was no such ID
        if (removed == null) {
            System.out.println("Person not found.");
        } else {
            System.out.println("Person " + removed.getPersonName() + " deleted successfully.");
        }
    }

    // ---------- 3. Search ----------
    private static void searchPerson() {
        int id = readInt("Enter Person ID to search: ");
        Person p = people.get(id);                       // null if there is no such ID
        if (p == null) {
            System.out.println("Person not found.");
        } else {
            System.out.println(p);                       // toString() is used automatically
        }
    }

    // ---------- 4. Display all ----------
    private static void displayAll() {
        if (people.isEmpty()) {
            System.out.println("Database is empty.");
            return;
        }
        for (Person p : people.values()) {               // every Person in the map
            System.out.println(p);
        }
    }

    // ---------- input helpers: keep asking until the input is valid ----------
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {          // e.g. "abc" instead of a number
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
                if (value > 0) {                         // weight and height must be > 0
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
