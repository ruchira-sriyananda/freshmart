package service;

import model.K2636550_User;
import model.K2636550_UserRole;
import repository.K2636550_PasswordHasher;
import repository.K2636550_UserRepository;

import java.util.Optional;

// Handles user authentication, registration, and profile updates with password hashing.
public class K2636550_AuthenticationService {
    private final K2636550_UserRepository userRepository = new K2636550_UserRepository();

    // Authenticates user by verifying username and salted SHA-256 hashed password.
    public Optional<K2636550_User> login(String username, String password) {
        Optional<K2636550_User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            K2636550_User user = userOpt.get();
            if (K2636550_PasswordHasher.verifyPassword(password, user.getPassword())) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    // Registers a new customer account in the system with hashed password.
    public boolean registerCustomer(String username, String password, String name, String email, String phone, String nic, String deliveryAddress) {
        if (userRepository.findByUsername(username).isPresent()) {
            return false;
        }
        String hashedPassword = K2636550_PasswordHasher.hashPassword(password);
        return userRepository.saveUser(username, hashedPassword, name, email, phone, nic, deliveryAddress, K2636550_UserRole.CUSTOMER);
    }

    // Updates existing user profile and login credentials.
    public boolean updateProfile(int userId, String username, String password, String name, String email, String phone, String nic, String deliveryAddress) {
        Optional<K2636550_User> existing = userRepository.findByUsername(username);
        if (existing.isPresent() && existing.get().getId() != userId) {
            return false;
        }

        // Check if password needs hashing or if existing hash should be kept
        String finalPassword = password;
        if (!password.contains("$")) {
            finalPassword = K2636550_PasswordHasher.hashPassword(password);
        }

        return userRepository.updateUserDetails(userId, username, finalPassword, name, email, phone, nic, deliveryAddress);
    }
}
