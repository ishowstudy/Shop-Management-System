
import java.util.*;
import java.time.*;
import java.nio.file.*;

public class main {
    static Scanner sc = new Scanner(System.in);
    static ArrayList<String> employees = new ArrayList<>();
    static ArrayList<String> attendance = new ArrayList<>();
    static ArrayList<String> clothingNotes = new ArrayList<>();
    static String shopName;

    public static void main(String[] args) {
        System.out.print("Enter your shop name: ");
        shopName = sc.nextLine();
        loadData();
        while (true) {
            System.out.println("\n===== " + shopName + " =====");
            System.out.println("1. Add Employee");
            System.out.println("2. View Employees");
            System.out.println("3. Mark Attendance");
            System.out.println("4. View Attendance");
            System.out.println("5. Monthly Attendance Report");
            System.out.println("6. Add Clothing Note");
            System.out.println("7. View Clothing Notes");
            System.out.println("8. Save and Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> addEmployee();
                case "2" -> showEmployees();
                case "3" -> markAttendance();
                case "4" -> showAttendance();
                case "5" -> monthlyReport();
                case "6" -> addNote();
                case "7" -> showNotes();
                case "8" -> {
                    saveData();
                    System.out.println("Data saved. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void loadData() {
        Path folder = Paths.get("data", safeFolderName(shopName));

        try {
            Path employeeFile = folder.resolve("employees.txt");
            Path attendanceFile = folder.resolve("attendance.txt");
            Path notesFile = folder.resolve("clothing-notes.txt");

            if (Files.exists(employeeFile)) {
                employees.addAll(Files.readAllLines(employeeFile));
            }
            if (Files.exists(attendanceFile)) {
                attendance.addAll(Files.readAllLines(attendanceFile));
            }
            if (Files.exists(notesFile)) {
                clothingNotes.addAll(Files.readAllLines(notesFile));
            }

            System.out.println("Previous records loaded successfully!");
        } catch (Exception e) {
            System.out.println("Error loading records: " + e.getMessage());
        }
    }

    static void addEmployee() {
        System.out.print("Employee name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        employees.add(name);
        System.out.println("Employee added successfully.");
    }

    static void showEmployees() {
        System.out.println("\n--- Employees ---");
        if (employees.isEmpty()) {
            System.out.println("No employees added yet.");
            return;
        }

        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i));
        }
    }

    static void markAttendance() {
        if (employees.isEmpty()) {
            System.out.println("Add an employee first.");
            return;
        }

        showEmployees();
        System.out.print("Enter employee number: ");
        int number = readNumber();

        if (number < 1 || number > employees.size()) {
            System.out.println("Invalid employee number.");
            return;
        }

        String name = employees.get(number - 1);
        String date = LocalDate.now().toString();

        for (String record : attendance) {
            String[] parts = record.split("\\|", -1);
            if (parts.length == 3
                    && parts[0].equals(date)
                    && parts[1].equals(name)) {
                System.out.println("Attendance already marked today.");
                return;
            }
        }

        System.out.println("1. Present");
        System.out.println("2. Absent");
        System.out.println("3. Half-Day");
        System.out.print("Choose attendance: ");
        String option = sc.nextLine();

        String status;
        if (option.equals("1")) status = "Present";
        else if (option.equals("2")) status = "Absent";
        else if (option.equals("3")) status = "Half-Day";
        else {
            System.out.println("Invalid option.");
            return;
        }

        attendance.add(date + "|" + name + "|" + status);
        System.out.println("Attendance marked: " + status);
    }

    static void showAttendance() {
        System.out.println("\n--- Attendance Records ---");
        if (attendance.isEmpty()) {
            System.out.println("No attendance records.");
            return;
        }
        for (String record : attendance) {
            System.out.println(record.replace("|", " - "));
        }
    }

    static void monthlyReport() {
        System.out.print("Enter month (YYYY-MM): ");
        String month = sc.nextLine().trim();

        for (String name : employees) {
            int present = 0, halfDay = 0, absent = 0;

            for (String record : attendance) {
                String[] parts = record.split("\\|", -1);
                if (parts.length != 3) continue;

                if (parts[1].equals(name)
                        && parts[0].startsWith(month)) {
                    if (parts[2].equals("Present")) present++;
                    else if (parts[2].equals("Half-Day")) halfDay++;
                    else if (parts[2].equals("Absent")) absent++;
                }
            }

            double credits = present + halfDay * 0.5;
            System.out.println(name + ": Present=" + present
                    + ", Half-Day=" + halfDay
                    + ", Absent=" + absent
                    + ", Attendance Credits=" + credits);
        }
    }

    static void addNote() {
        System.out.print("Employee/customer name: ");
        String name = sc.nextLine();

        System.out.print("Clothing or work details: ");
        String details = sc.nextLine();

        clothingNotes.add(LocalDate.now() + "|" + name + "|" + details);
        System.out.println("Note added.");
    }

    static void showNotes() {
        System.out.println("\n--- Clothing Notes ---");
        if (clothingNotes.isEmpty()) {
            System.out.println("No notes available.");
            return;
        }
        for (String note : clothingNotes) {
            System.out.println(note.replace("|", " - "));
        }
    }

    static int readNumber() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static void saveData() {
        try {
            Path folder = Paths.get("data", safeFolderName(shopName));
            Files.createDirectories(folder);

            Files.write(folder.resolve("employees.txt"), employees);
            Files.write(folder.resolve("attendance.txt"), attendance);
            Files.write(folder.resolve("clothing-notes.txt"), clothingNotes);

            System.out.println("Files saved in: " + folder.toAbsolutePath());
        } catch (Exception e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    static String safeFolderName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_-]", "_");
    }
}

