package com.example.util;

import com.example.EmailValidator;
import com.example.Main;
import com.example.dao.UserDAO;
import com.example.dao.UserDAOImpl;
import com.example.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;


public class ConsoleUtil {

    private final UserDAO userDao;
    private final ScannerWrapper scanner;
    private static final Logger logger= LoggerFactory.getLogger(ConsoleUtil.class);


    public ConsoleUtil() {
        this.userDao = new UserDAOImpl();
        this.scanner = new ScannerWrapperImpl();
    }

    // Конструктор для тестов
    public ConsoleUtil(UserDAO userDao, ScannerWrapper scanner) {
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void createUser() {
        try {
        System.out.print("Enter user name /or nickname --> ");
        String name = scanner.nextLine().trim();

        String email = "";
        do {
            System.out.print("Enter email: ");
            email = scanner.nextLine().trim();

            if (EmailValidator.isValid(email)) {
                logger.info(GREEN + "✓ Email корректен!" + RESET);
                break;
            } else {
                logger.info(RED + "✗ Неверный формат email! Пример: user@example.com" + RESET);
            }
        } while (true);

        System.out.print("Enter age: ");
        int age = Integer.parseInt(scanner.nextLine().trim());

        if (name.isEmpty() || email.isEmpty()) {
            logger.error(RED + "Name and email cannot be empty!" + RESET);
            return;
        }

        User user = new User(name, email, age);
        Optional<Long> userId = userDao.createUser(user);

        if (userId.isPresent()) {
            logger.info(GREEN + "User created successfully with ID: {}", userId.get() + RESET);
        } else {
            logger.error(RED + "Failed to create user. Email might already exist." + RESET);
        }
    } catch (NumberFormatException e) {
        logger.error(RED + "Invalid age format! Please enter a number." + RESET);
    }
    }

    public void getUserById() {
        logger.info(CYAN + "--> Get User by ID" + RESET);

        try {
            System.out.print("Enter User ID: ");
            Long id = Long.parseLong(scanner.nextLine().trim());

            Optional<User> user = userDao.getUserById(id);
            if (user.isPresent()) {
                logger.info(GREEN + "User found: {}", user.get() + RESET);
            } else {
                logger.info(RED + "User not found with ID: {}", id + RESET);
            }
        } catch (NumberFormatException e) {
            logger.error(RED + "Invalid ID format!" + RESET);
        }
    }

    public void getAllUsers() {
        logger.info(CYAN + "--> show All Users" + RESET);
        List<User> users = userDao.getAllUsers();
        if (users.isEmpty()) {
            logger.info(YELLOW + "No users found." + RESET);
        } else {
            logger.info(MAGENTA + "Total users = {}", users.size() + RESET);
            users.forEach(System.out::println);

        }
    }

    public void updateUser() {
        logger.info("\n--> Update User");

        try {
            System.out.print("Enter User ID to update: ");
            Long id = Long.parseLong(scanner.nextLine().trim());

            Optional<User> userOpt = userDao.getUserById(id);
            if (userOpt.isEmpty()) {
                logger.info(RED + "User not found with ID: {}", id + RESET);
                return;
            }

            User user = userOpt.get();
            logger.info("Current user: {}", user);

            System.out.print("Enter new name (press Enter to keep current): ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                name = null;
            }

            System.out.print("Enter new email (press Enter to keep current): ");
            String email = "";
            do {
                System.out.print("Enter email: ");
                email = scanner.nextLine().trim();
                if (email.isEmpty()) {
                    email = null;
                }
                else if (EmailValidator.isValid(email)) {
                    logger.info(GREEN + "✓ Email корректен!" + RESET);
                    break;
                } else {
                    logger.info(RED + "✗ Неверный формат email! Пример: user@example.com" + RESET);
                }
            } while (true);

            System.out.print("Enter new age (press Enter to keep current): ");
            String ageInput = scanner.nextLine().trim();
            Integer ageInt = null;
            if (!ageInput.isEmpty()) {
                ageInt = Integer.parseInt(ageInput);
            }

            boolean success = userDao.updateUser(id, name, email, ageInt);
            if (success) {
                logger.info(GREEN + "User updated successfully." + RESET);
            } else {
                logger.error("Failed to update user.");
            }
        } catch (NumberFormatException e) {
            logger.error(RED + "Invalid number format!" + RESET);
        }
    }

    public void deleteUser() {
        logger.info("\n --> Delete User");

        try {
            System.out.print("Enter User ID to delete: ");
            Long id = Long.parseLong(scanner.nextLine().trim());

            System.out.print("Are you sure you want to delete user with ID " + id + "? (y/N): ");
            String confirmation = scanner.nextLine().trim();

            if (confirmation.equalsIgnoreCase("y")) {
                boolean success = userDao.deleteUser(id);
                if (success) {
                    logger.info(GREEN + "User deleted successfully." + RESET);
                } else {
                    logger.error(RED + "Failed to delete user or user not found." + RESET);
                }
            } else {
                logger.info("Deletion cancelled.");
            }
        } catch (NumberFormatException e) {
            logger.info(RED + "Invalid ID format!" + RESET);
        }
    }

    public void getUserByEmail() {
        logger.info("\n[] Find User by Email");

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();

        Optional<User> user = userDao.getUserByEmail(email);
        if (user.isPresent()) {
            System.out.println(BLUE + "User found:" + RESET);
            System.out.println(user.get());
        } else {
            logger.info(RED + "User not found with email: {}", email + RESET);
        }
    }

    // ANSI escape codes
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

}