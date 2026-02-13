package view;

import model.dto.StudentRequestDto;
import model.dto.StudentResponseDto;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.CellStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class StudentView {

    // ==================== CONSTANTS ====================

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // Validation Constants
    private static final int MIN_NAME_LENGTH = 3;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MIN_AGE_YEARS = 5;
    private static final int MAX_AGE_YEARS = 100;
    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 100;
    private static final int DEFAULT_LIMIT = 10;
    private static final int DEFAULT_OFFSET = 0;

    // UI Constants
    private static final String BORDER_LINE = "******************************************";
    private static final String SEPARATOR = "─────────────────────────────────────────";

    // Symbols
    private static final String SUCCESS_SYMBOL = "✓";
    private static final String ERROR_SYMBOL = "✗";
    private static final String INFO_SYMBOL = "ℹ";
    private static final String PROMPT_SYMBOL = "[+]";


    private String getValidFullName() {
        while (true) {
            System.out.print(PROMPT_SYMBOL + " Enter student full name: ");
            String fullName = SCANNER.nextLine().trim();

            // Validation: Name cannot be empty
            if (fullName.isEmpty()) {
                displayError("Name cannot be empty! Please try again.");
                continue;
            }

            // Validation: Name length check
            if (fullName.length() < MIN_NAME_LENGTH) {
                displayError("Name must be at least " + MIN_NAME_LENGTH + " characters! Please try again.");
                continue;
            }

            if (fullName.length() > MAX_NAME_LENGTH) {
                displayError("Name cannot exceed " + MAX_NAME_LENGTH + " characters! Please try again.");
                continue;
            }

            // Validation: Name should only contain letters, spaces, and common name characters
            if (!fullName.matches("[a-zA-Z][a-zA-Z .'-]*")) {
                displayError("Name should only contain letters, spaces, periods, hyphens, and apostrophes!");
                continue;
            }

            // Validation: Check for multiple consecutive spaces
            if (fullName.contains("  ")) {
                displayError("Name cannot contain multiple consecutive spaces!");
                continue;
            }

            return capitalizeFullName(fullName);
        }
    }


    private String capitalizeFullName(String fullName) {
        String[] words = fullName.split("\\s+");
        StringBuilder capitalized = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                capitalized.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        return capitalized.toString().trim();
    }


    private String getValidGender() {
        while (true) {
            System.out.print(PROMPT_SYMBOL + " Enter student gender (MALE/FEMALE or M/F): ");
            String gender = SCANNER.nextLine().trim().toUpperCase();

            // Accept shorthand notation
            if (gender.equals("M")) {
                gender = "MALE";
            } else if (gender.equals("F")) {
                gender = "FEMALE";
            }

            // Validation: Gender must be MALE or FEMALE
            if (gender.equals("MALE") || gender.equals("FEMALE")) {
                return gender;
            }

            displayError("Invalid gender! Please enter MALE, FEMALE, M, or F.");
        }
    }


    private LocalDate getValidBirthDate() {
        while (true) {
            System.out.print(PROMPT_SYMBOL + " Enter student date of birth (DD-MM-YYYY): ");
            String dateInput = SCANNER.nextLine().trim();

            try {
                // Parse the date
                LocalDate birthDate = LocalDate.parse(dateInput, DATE_FORMATTER);
                LocalDate today = LocalDate.now();

                // Validation: Birth date cannot be in the future
                if (birthDate.isAfter(today)) {
                    displayError("Birth date cannot be in the future! Please try again.");
                    continue;
                }

                // Validation: Minimum age check (e.g., student should be at least 5 years old)
                LocalDate minBirthDate = today.minusYears(MIN_AGE_YEARS);
                if (birthDate.isAfter(minBirthDate)) {
                    displayError("Student must be at least " + MIN_AGE_YEARS + " years old! Please try again.");
                    continue;
                }

                // Validation: Maximum age check
                LocalDate maxBirthDate = today.minusYears(MAX_AGE_YEARS);
                if (birthDate.isBefore(maxBirthDate)) {
                    displayError("Birth date is too far in the past! Please try again.");
                    continue;
                }

                // Show calculated age for confirmation
                int age = today.getYear() - birthDate.getYear();
                if (today.getDayOfYear() < birthDate.getDayOfYear()) {
                    age--;
                }
                displayInfo("Calculated age: " + age + " years");

                return birthDate;

            } catch (DateTimeParseException e) {
                displayError("Invalid date format! Please use DD-MM-YYYY format (e.g., 15-03-2010).");
            }
        }
    }

    private int getValidStudentId(String action) {
        while (true) {
            System.out.println();
            System.out.print(PROMPT_SYMBOL + " Enter student ID to " + action + ": ");
            String input = SCANNER.nextLine().trim();

            try {
                int id = Integer.parseInt(input);

                // Validation: ID must be positive
                if (id <= 0) {
                    displayError("Student ID must be a positive number! Please try again.");
                    continue;
                }

                return id;

            } catch (NumberFormatException e) {
                displayError("Invalid input! Please enter a valid number.");
            }
        }
    }


    public int[] getPaginationParams() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("         PAGINATION OPTIONS");
        System.out.println(SEPARATOR);

        // Get offset
        int offset = getValidOffset();

        // Get limit
        int limit = getValidLimit();

        displaySuccess("Pagination set: Offset=" + offset + ", Limit=" + limit);

        return new int[]{offset, limit};
    }


    private int getValidOffset() {
        while (true) {
            System.out.print(PROMPT_SYMBOL + " Enter offset (starting position, default " + DEFAULT_OFFSET + "): ");
            String input = SCANNER.nextLine().trim();

            if (input.isEmpty()) {
                return DEFAULT_OFFSET;
            }

            try {
                int offset = Integer.parseInt(input);

                if (offset < 0) {
                    displayError("Offset must be non-negative! Please try again.");
                    continue;
                }

                return offset;

            } catch (NumberFormatException e) {
                displayError("Invalid input! Please enter a valid number.");
            }
        }
    }

    private int getValidLimit() {
        while (true) {
            System.out.print(PROMPT_SYMBOL + " Enter limit (number of records, default " + DEFAULT_LIMIT + "): ");
            String input = SCANNER.nextLine().trim();

            if (input.isEmpty()) {
                return DEFAULT_LIMIT;
            }

            try {
                int limit = Integer.parseInt(input);

                if (limit < MIN_LIMIT) {
                    displayError("Limit must be at least " + MIN_LIMIT + "! Please try again.");
                    continue;
                }

                if (limit > MAX_LIMIT) {
                    displayError("Limit cannot exceed " + MAX_LIMIT + "! Please try again.");
                    continue;
                }

                return limit;

            } catch (NumberFormatException e) {
                displayError("Invalid input! Please enter a valid number.");
            }
        }
    }

    public StudentRequestDto displayStudentCreateDto() {
        displaySectionHeader("Create New Student");

        String fullName = getValidFullName();
        String gender = getValidGender();
        LocalDate birthDate = getValidBirthDate();

        displaySuccess("Student information collected successfully!");

        return new StudentRequestDto(fullName, birthDate, gender);
    }

    public StudentRequestDto displayStudentUpdateDto() {
        displaySectionHeader("Enter New Student Information");

        String fullName = getValidFullName();
        String gender = getValidGender();
        LocalDate birthDate = getValidBirthDate();

        displaySuccess("Updated information collected successfully!");

        return new StudentRequestDto(fullName, birthDate, gender);
    }

    public int getStudentIdForUpdate() {
        return getValidStudentId("update");
    }

    public int deleteStudent() {
        return getValidStudentId("delete");
    }


    public boolean confirmRemoval(int studentId) {
        System.out.print("\n⚠ Are you sure you want to delete student ID " + studentId + "? (yes/no): ");
        String response = SCANNER.nextLine().trim().toLowerCase();
        return response.equals("yes") || response.equals("y");
    }

    public void displaySingleStudent(StudentResponseDto student) {
        Table table = new Table(4, BorderStyle.CLASSIC);

        // Header
        table.addCell("Student Information",
                new CellStyle(CellStyle.HorizontalAlign.center), 4);

        // Data rows
        table.addCell("ID");
        table.addCell(student.id().toString(), 3);

        table.addCell("Full Name");
        table.addCell(student.fullName(), 3);

        table.addCell("Gender");
        table.addCell(student.gender(), 3);

        table.addCell("Date of Birth");
        table.addCell(student.birthDate(), 3);

        System.out.println("\n" + table.render());
    }

    public void displayStudentList(List<StudentResponseDto> students) {
        if (students.isEmpty()) {
            displayWarning("No students found in the specified range.");
            return;
        }

        Table table = new Table(4, BorderStyle.CLASSIC);

        // Header with count
        table.addCell("Student List (" + students.size() + " record" + (students.size() == 1 ? "" : "s") + ")",
                new CellStyle(CellStyle.HorizontalAlign.center), 4);

        // Column headers
        String[] headers = {"ID", "Full Name", "Gender", "Date of Birth"};
        for (String header : headers) {
            table.addCell(header, new CellStyle(CellStyle.HorizontalAlign.center));
        }

        // Data rows
        students.forEach(student -> {
            table.addCell(student.id().toString());
            table.addCell(student.fullName());
            table.addCell(student.gender());
            table.addCell(student.birthDate());
        });

        System.out.println("\n" + table.render());
    }

    public int showMenuAndGetOption() {
        while (true) {
            displayMainMenu();

            try {
                int choice = Integer.parseInt(SCANNER.nextLine().trim());

                if (choice >= 0 && choice <= 4) {
                    return choice;
                } else {
                    displayError("Invalid option! Please enter a number between 0 and 4.");
                }

            } catch (NumberFormatException e) {
                displayError("Invalid input! Please enter a valid number.");
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n" + BORDER_LINE);
        System.out.println("*   STUDENT MANAGEMENT SYSTEM - MENU     *");
        System.out.println(BORDER_LINE);
        System.out.println("  1. Create Student");
        System.out.println("  2. List Students (with Pagination)");
        System.out.println("  3. Update Student");
        System.out.println("  4. Delete Student");
        System.out.println("  0. Exit");
        System.out.println(SEPARATOR);
        System.out.print("  Enter your choice: ");
    }


    private void displaySectionHeader(String title) {
        System.out.println("\n" + SEPARATOR);
        System.out.println("  " + title.toUpperCase());
        System.out.println(SEPARATOR);
    }


    public void displaySuccess(String message) {
        System.out.println(SUCCESS_SYMBOL + " " + message);
    }


    private void displayError(String message) {
        System.out.println(ERROR_SYMBOL + " " + message);
    }


    private void displayInfo(String message) {
        System.out.println(INFO_SYMBOL + " " + message);
    }


    private void displayWarning(String message) {
        System.out.println("⚠ " + message);
    }


    public void displayGoodbyeMessage() {
        System.out.println("\n" + BORDER_LINE);
        System.out.println("  Thank you for using the Student");
        System.out.println("  Management System. Goodbye!");
        System.out.println(BORDER_LINE + "\n");
    }


    public void pauseForUser() {
        System.out.print("\nPress Enter to continue...");
        SCANNER.nextLine();
    }


    public void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            // If clearing fails, just print newlines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    public void close() {
        if (SCANNER != null) {
            SCANNER.close();
        }
    }
}