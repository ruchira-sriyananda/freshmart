package view;

import model.K2636550_Administrator;
import model.K2636550_Customer;
import model.K2636550_User;
import model.K2636550_UserRole;
import repository.K2636550_DatabaseConnection;
import service.K2636550_AuthenticationService;

import java.util.Optional;
import java.util.Scanner;

// Manages the main landing menu, user login, and customer registration workflows.
public class K2636550_MainMenu {
    private final K2636550_AuthenticationService authService = new K2636550_AuthenticationService();
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        K2636550_DatabaseConnection.initializeDatabase();

        while (true) {
            K2636550_ConsoleTheme.printMainHeader("WELCOME TO FRESHMART CLI");
            K2636550_ConsoleTheme.printOption(1, "Login to Account");
            K2636550_ConsoleTheme.printOption(2, "Register New Customer Account");
            K2636550_ConsoleTheme.printOption(3, "Exit Application");
            System.out.println(K2636550_ConsoleTheme.BRIGHT_BLACK + "----------------------------------------------------" + K2636550_ConsoleTheme.RESET);

            int choice;
            try {
                choice = K2636550_InputValidator.getValidInt(scanner, "Select choice: ");
            } catch (K2636550_BackException e) {
                K2636550_ConsoleTheme.printInfo("Exiting or already at main menu.");
                continue;
            }

            try {
                switch (choice) {
                    case 1 -> handleLogin();
                    case 2 -> handleRegister();
                    case 3 -> {
                        K2636550_ConsoleTheme.printInfo("Thank you for using FreshMart. Goodbye!");
                        return;
                    }
                    default -> K2636550_ConsoleTheme.printError("Invalid choice. Please select 1, 2, or 3.");
                }
            } catch (K2636550_BackException e) {
                K2636550_ConsoleTheme.printInfo("Returning to Main Menu...");
            }
        }
    }

    private void handleLogin() {
        K2636550_ConsoleTheme.printSectionHeader("ACCOUNT LOGIN");
        String username = K2636550_InputValidator.getValidString(scanner, "Username: ");
        String password = K2636550_InputValidator.getValidString(scanner, "Password: ");

        Optional<K2636550_User> userOpt = authService.login(username, password);
        if (userOpt.isPresent()) {
            K2636550_User user = userOpt.get();
            K2636550_ConsoleTheme.printSuccess("Login successful! Welcome back, " + user.getName() + " [" + user.getRole() + "]");
            if (user.getRole() == K2636550_UserRole.ADMIN) {
                new K2636550_AdminMenu((K2636550_Administrator) user, scanner).show();
            } else {
                new K2636550_CustomerMenu((K2636550_Customer) user, scanner).show();
            }
        } else {
            K2636550_ConsoleTheme.printError("Invalid username or password. Please try again.");
        }
    }

    private void handleRegister() {
        K2636550_ConsoleTheme.printSectionHeader("CUSTOMER REGISTRATION");
        String username = K2636550_InputValidator.getValidUsername(scanner, "Choose Username (no spaces, min 3 chars): ");
        String password = K2636550_InputValidator.getValidString(scanner, "Choose Password: ");
        String name = K2636550_InputValidator.getValidString(scanner, "Full Name: ");
        String email = K2636550_InputValidator.getValidEmail(scanner, "Email Address (e.g. user@domain.com): ");
        String phone = K2636550_InputValidator.getValidPhone(scanner, "Phone Number (e.g. 0741144268 or 741144268): ");
        String nic = K2636550_InputValidator.getValidNIC(scanner, "NIC Number: ");
        String address = K2636550_InputValidator.getValidString(scanner, "Delivery Address: ");

        boolean success = authService.registerCustomer(username, password, name, email, phone, nic, address);
        if (success) {
            K2636550_ConsoleTheme.printSuccess("Registration successful! You can now log in.");
        } else {
            K2636550_ConsoleTheme.printError("Registration failed. Username may already exist.");
        }
    }
}
