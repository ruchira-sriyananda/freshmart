package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.NoSuchElementException;

// Utility class for console input validation, format enforcement, date validation, and global 'back' navigation.
public class K2636550_InputValidator {

    // Reads and validates integer input, checking for empty entries, valid numeric parsing, and intercepts 'back' commands.
    public static int getValidInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(K2636550_ConsoleTheme.formatPrompt(prompt));
            try {
                if (!scanner.hasNextLine()) {
                    throw new K2636550_BackException();
                }
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("back")) {
                    throw new K2636550_BackException();
                }
                if (line.isEmpty()) {
                    K2636550_ConsoleTheme.printError("Input cannot be empty. Please enter a valid integer or type 'back'.");
                    continue;
                }
                return Integer.parseInt(line);
            } catch (NoSuchElementException | IllegalStateException e) {
                throw new K2636550_BackException();
            } catch (NumberFormatException e) {
                K2636550_ConsoleTheme.printError("Invalid input. Please enter a valid integer or type 'back'.");
            }
        }
    }

    // Reads and validates integer input within a specified range [min, max].
    public static int getValidIntRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            int val = getValidInt(scanner, prompt);
            if (val >= min && val <= max) {
                return val;
            }
            K2636550_ConsoleTheme.printError(String.format("Invalid choice. Please select an option between %d and %d.", min, max));
        }
    }

    // Reads and validates double/decimal input, checking for empty entries, valid numeric parsing, and intercepts 'back' commands.
    public static double getValidDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(K2636550_ConsoleTheme.formatPrompt(prompt));
            try {
                if (!scanner.hasNextLine()) {
                    throw new K2636550_BackException();
                }
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("back")) {
                    throw new K2636550_BackException();
                }
                if (line.isEmpty()) {
                    K2636550_ConsoleTheme.printError("Input cannot be empty. Please enter a valid number or type 'back'.");
                    continue;
                }
                double val = Double.parseDouble(line);
                if (Double.isNaN(val) || Double.isInfinite(val)) {
                    K2636550_ConsoleTheme.printError("Invalid numeric value (NaN or Infinite). Please enter a valid number.");
                    continue;
                }
                return val;
            } catch (NoSuchElementException | IllegalStateException e) {
                throw new K2636550_BackException();
            } catch (NumberFormatException e) {
                K2636550_ConsoleTheme.printError("Invalid input. Please enter a valid number or type 'back'.");
            }
        }
    }

    // Reads and validates strictly positive double numbers (> 0).
    public static double getValidPositiveDouble(Scanner scanner, String prompt) {
        while (true) {
            double val = getValidDouble(scanner, prompt);
            if (val > 0) {
                return val;
            }
            K2636550_ConsoleTheme.printError("Value must be strictly greater than 0. Please try again.");
        }
    }

    // Reads and validates non-negative double numbers (>= 0).
    public static double getValidNonNegativeDouble(Scanner scanner, String prompt) {
        while (true) {
            double val = getValidDouble(scanner, prompt);
            if (val >= 0) {
                return val;
            }
            K2636550_ConsoleTheme.printError("Value cannot be negative. Please try again.");
        }
    }

    // Reads non-empty text string input and intercepts 'back' commands for menu navigation.
    public static String getValidString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(K2636550_ConsoleTheme.formatPrompt(prompt));
            try {
                if (!scanner.hasNextLine()) {
                    throw new K2636550_BackException();
                }
                String val = scanner.nextLine().trim();
                if (val.equalsIgnoreCase("back")) {
                    throw new K2636550_BackException();
                }
                if (!val.isEmpty()) {
                    return val;
                }
                K2636550_ConsoleTheme.printError("Input cannot be empty. Please try again or type 'back'.");
            } catch (NoSuchElementException | IllegalStateException e) {
                throw new K2636550_BackException();
            }
        }
    }

    // Validates delivery dates enforcing YYYY-MM-DD format, prohibiting past dates and same-day delivery.
    public static String getValidFutureDate(Scanner scanner, String prompt) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        while (true) {
            String input = getValidString(scanner, prompt);
            try {
                LocalDate date = LocalDate.parse(input, formatter);
                LocalDate today = LocalDate.now();

                if (date.isBefore(today)) {
                    K2636550_ConsoleTheme.printError("Past delivery dates are prohibited. Please select a future date.");
                    continue;
                }
                if (date.isEqual(today)) {
                    K2636550_ConsoleTheme.printError("Same-day delivery is prohibited. Please select a future delivery date (starting tomorrow).");
                    continue;
                }
                return date.format(formatter);
            } catch (DateTimeParseException e) {
                K2636550_ConsoleTheme.printError("Invalid date format. Please use YYYY-MM-DD (e.g. 2026-04-15).");
            }
        }
    }

    // Enforces valid email address syntax requiring '@' and '.' characters in standard format.
    public static String getValidEmail(Scanner scanner, String prompt) {
        while (true) {
            String email = getValidString(scanner, prompt);
            if (email.contains("@") && email.contains(".") && email.indexOf('@') < email.lastIndexOf('.')) {
                return email;
            }
            K2636550_ConsoleTheme.printError("Invalid email format (e.g. user@domain.com). Please try again or type 'back'.");
        }
    }

    // Validates Sri Lankan phone numbers (10 digits starting with 0, 9 digits without leading 0, or +94 international format).
    public static String getValidPhone(Scanner scanner, String prompt) {
        while (true) {
            String phone = getValidString(scanner, prompt);
            String digitsOnly = phone.replaceAll("[^0-9]", "");
            if (digitsOnly.length() >= 9 && digitsOnly.length() <= 12) {
                if (digitsOnly.length() == 9 && digitsOnly.startsWith("7")) {
                    return "0" + digitsOnly;
                }
                return phone;
            }
            K2636550_ConsoleTheme.printError("Invalid phone number (e.g. 0741144268 or 741144268). Please try again or type 'back'.");
        }
    }

    // Validates username formatting ensuring no spaces and a minimum length of 3 characters.
    public static String getValidUsername(Scanner scanner, String prompt) {
        while (true) {
            String username = getValidString(scanner, prompt);
            if (!username.contains(" ") && username.length() >= 3) {
                return username;
            }
            K2636550_ConsoleTheme.printError("Invalid username (must be at least 3 characters with no spaces). Please try again or type 'back'.");
        }
    }

    // Validates Sri Lankan NIC format based on full Date of Birth (YYYY-MM-DD) input.
    public static String getValidNIC(Scanner scanner, String prompt) {
        while (true) {
            String dobStr = getValidString(scanner, "Enter Date of Birth (YYYY-MM-DD, e.g. 1995-08-15): ");
            int birthYear = 1990;
            try {
                if (dobStr.contains("-")) {
                    String[] parts = dobStr.split("-");
                    birthYear = Integer.parseInt(parts[0]);
                } else if (dobStr.length() >= 4) {
                    birthYear = Integer.parseInt(dobStr.substring(0, 4));
                }
            } catch (Exception e) {
                K2636550_ConsoleTheme.printError("Invalid date format. Please use YYYY-MM-DD.");
                continue;
            }

            String nic = getValidString(scanner, prompt);

            if (birthYear >= 2000) {
                if (nic.matches("^\\d{12}$")) {
                    return nic;
                }
                K2636550_ConsoleTheme.printError("For birth year 2000 and above (" + birthYear + "), NIC must be exactly 12 digits (e.g. 200012345678). Please try again.");
            } else {
                if (nic.matches("^\\d{9}[vVxX]$")) {
                    return nic.toUpperCase();
                }
                K2636550_ConsoleTheme.printError("For birth years before 2000 (" + birthYear + "), NIC must be 10 characters ending with V or X (e.g. 901234567V). Please try again.");
            }
        }
    }
}
