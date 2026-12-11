package com.scc.ui;
import com.scc.dao.UserDao;
import com.scc.model.User;
import com.scc.dao.ActivityLogDao;
import java.util.List;
import java.util.Scanner;
import com.scc.model.ActivityLog;
import com.scc.dao.CylinderDao;
import com.scc.model.Cylinder;
import com.scc.dao.TransactionDao;
import com.scc.model.Transaction;
import com.scc.dao.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminMenu {
    private final CylinderDao cylinderDao = new CylinderDao();
    private final TransactionDao transactionDao = new TransactionDao();
    private final UserDao userDao;
    private final ActivityLogDao activityLogDao = new ActivityLogDao();
    private final Scanner scanner;

    public AdminMenu(UserDao userDao, Scanner scanner){
        this.userDao = userDao;
        this.scanner = scanner;
    }
    public void display (User admin){
        boolean loggedIn = true;

        while(loggedIn){
            System.out.println("\n+=========================+");
            System.out.println("|     ADMIN DASHBOARD     |");
            System.out.println("+=========================+");
            System.out.println("[1] Manage Users");
            System.out.println("[2] Manage LPG Assets");
            System.out.println("[3] View Transactions");
            System.out.println("[4] Generate Reports");
            System.out.println("[5] View System Audit Logs");
            System.out.println("[6] Logout");
            System.out.println("===========================");
            System.out.print("Enter Choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    boolean manageUsers = true;

                    while (manageUsers) {
                        System.out.println("\n+=========================+");
                        System.out.println("|       MANAGE USERS      |");
                        System.out.println("+=========================+");
                        System.out.println("[1] View Users");
                        System.out.println("[2] View Pending User Approvals");
                        System.out.println("[3] Approve User Registration");
                        System.out.println("[4] Reject User Registration");
                        System.out.println("[5] Add New User");
                        System.out.println("[6] Update User Role/Status");
                        System.out.println("[7] Update User Information");
                        System.out.println("[8] Delete User Account");
                        System.out.println("[9] Back");
                        System.out.println("===========================");
                        System.out.print("Enter Choice: ");

                        String sub_choice = scanner.nextLine().trim();

                        switch (sub_choice) {
                            case "1":
                                viewALlUser();
                                break;
                            case "2":
                                viewPendingUsers();
                                break;
                            case "3":
                                approvedUser(admin);
                                break;
                            case "4":
                                rejectUser(admin);
                                break;
                            case "5":
                                addNewUser(admin);
                                break;
                            case "6":
                                updateUser(admin);
                                break;
                            case "7":
                                updateUserInformation(admin);
                                break;
                            case "8":
                                deleteUser(admin);
                            case "9":
                                manageUsers = false;
                                System.out.println("Returning to Admin Main Menu...");
                                break;
                            default:
                                System.out.println("Invalid Option!");
                        }
                    }
                    break;

                case "2":
                    manageLPGAssets(admin);
                    break;

                case "3":
                    viewTransactions();
                    break;

                case "4":
                    generateReports();
                    break;

                case "5":
                    manageAuditLogs(admin);
                    break;

                case "6":
                    activityLogDao.logAction(
                            admin.user_id(),
                            "LOGOUT",
                            "User " + admin.username() + " (ID: " + admin.user_id() + ") logged out."
                    );

                    loggedIn = false;
                    System.out.println("Logging out...");
                    break;

                default:
                    System.out.println("Invalid Option!");
            }

        }
    }

    private void clearHistoricalLogs(User currentAdmin) {

        System.out.println("\nWARNING: You are about to clear all historical logs.");
        System.out.println("This operation cannot be undone.");
        System.out.print("Are you sure? (Y/N): ");

        String confirmation = scanner.nextLine().trim().toUpperCase();

        if (!confirmation.equals("Y")) {
            System.out.println("-> Operation Cancelled.");
            return;
        }

        if (activityLogDao.clearAllLogs()) {

            System.out.println("-> Historical logs cleared successfully.");

            activityLogDao.logAction(
                    currentAdmin.user_id(),
                    "LOG_MANAGEMENT",
                    "Admin " + currentAdmin.user_id() +
                            " cleared historical activity logs."
            );

        } else {
            System.out.println("-> Failed to clear historical logs.");
        }
    }

    private void displayUserTable(List<User> users, String title){
        System.out.println("\n====================" + title + "=======================");

        if(users.isEmpty()){
            System.out.println("-> No records found");
            return;
        }


        System.out.println("+------+-----------------+----------------------+---------------+--------------------+----------+");
        System.out.printf("| %-4s | %-15s | %-20s | %-13s | %-18s | %-8s |%n",
                "ID", "Username", "Name", "Contact", "Role", "Status");
        System.out.println("+------+-----------------+----------------------+---------------+--------------------+----------+");
            for(User u : users){
                System.out.printf("| %-4s | %-15s | %-20s | %-13s | %-18s | %-8s |%n",
                        u.user_id(), u.username(), u.name(), u.contact(), u.role(), u.status());
            }
        System.out.println("+------+-----------------+----------------------+---------------+--------------------+----------+");
    }
    private void viewALlUser(){
        displayUserTable(userDao.getAllUser(), "ALL REGISTERED USER");
    }

    private void viewPendingUsers(){
        displayUserTable(userDao.getPendingUser(), "PENDING APPROVALS");
    }

    private void viewAllSystemLogs() {
        List<ActivityLog> logs = activityLogDao.getAllLogs();
        displayActivityLogs(logs);
    }

    private void displayActivityLogs(List<ActivityLog> logs) {

        System.out.println("\n========================== SYSTEM AUDIT LOGS ==========================");

        if (logs.isEmpty()) {
            System.out.println("-> No activity records found.");
            return;
        }

        System.out.printf(
                "%-5s | %-8s | %-18s | %-45s | %-20s%n",
                "ID", "User ID", "Action Type", "Description", "Timestamp"
        );

        System.out.println("-------------------------------------------------------------------------------------------------------------");

        for (ActivityLog log : logs) {

            String description = log.description();

            if (description.length() > 45) {
                description = description.substring(0, 42) + "...";
            }

            System.out.printf(
                    "%-5d | %-8d | %-18s | %-45s | %-20s%n",
                    log.id(),
                    log.userId(),
                    log.actionType(),
                    description,
                    log.timestamp()
            );
        }

        System.out.println("-------------------------------------------------------------------------------------------------------------");
    }

    private void filterLogsByUserId() {

        // Display registered users first
        List<User> users = userDao.getAllUser();

        displayUserTable(users, "SELECT USER TO VIEW ACTIVITY LOGS");

        if (users.isEmpty()) {
            return;
        }

        int userId = readIntInput("Enter User ID to view logs (or 0 to cancel): ");

        if (userId == 0) {
            System.out.println("-> Operation Cancelled.");
            return;
        }

        // Check if the selected user exists
        boolean exists = users.stream()
                .anyMatch(u -> u.user_id() == userId);

        if (!exists) {
            System.out.println("-> [ERROR] User ID not found.");
            return;
        }

        // Retrieve and display selected user's logs
        List<ActivityLog> logs = activityLogDao.getLogsByUserId(userId);

        displayActivityLogs(logs);
    }



    private void manageAuditLogs(User currentAdmin) {

        boolean viewingLogs = true;

        while (viewingLogs) {

            System.out.println("\n+=============================+");
            System.out.println("|      SYSTEM AUDIT LOGS      |");
            System.out.println("+=============================+");
            System.out.println("[1] View All System Logs");
            System.out.println("[2] Filter Logs by User ID");
            System.out.println("[3] Clear Historical Logs");
            System.out.println("[4] Back");
            System.out.println("===============================");
            System.out.print("Enter Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> viewAllSystemLogs();
                case "2" -> filterLogsByUserId();
                case "3" -> clearHistoricalLogs(currentAdmin);
                case "4" -> {
                    viewingLogs = false;
                    System.out.println("Returning to Admin Dashboard...");
                }
                default -> System.out.println("Invalid Option!");
            }
        }
    }

    private void approvedUser(User currentAdmin) {
        List<User> pendingUsers = userDao.getPendingUser();
        displayUserTable(pendingUsers, "PENDING APPROVALS");

        if (pendingUsers.isEmpty()) {
            return;
        }

        System.out.print("Enter user ID to approve (or 0 to cancel): ");
        int userId;

        try {
            userId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println(" -> [ERROR] Please enter a valid number.");
            return;
        }

        if (userId == 0) {
            System.out.println(" -> Operation Cancelled");
            return;
        }

        boolean exists = pendingUsers.stream()
                .anyMatch(u -> u.user_id() == userId);

        if (!exists) {
            System.out.println(" -> [ERROR] User ID not found");
            return;
        }

        if (userDao.approveUser(userId)) {
            activityLogDao.logAction(
                    currentAdmin.user_id(),
                    "ACCOUNT_MANAGEMENT",
                    "Admin " + currentAdmin.user_id() +
                            " approved User " + userId + "."
            );
        }
    }

    private void rejectUser(User currentAdmin) {

        List<User> pendingUsers = userDao.getPendingUser();

        displayUserTable(pendingUsers, "PENDING APPROVALS");

        if (pendingUsers.isEmpty()) {
            return;
        }

        int userId = readIntInput(
                "Enter User ID to reject (or 0 to cancel): "
        );

        if (userId == 0) {
            System.out.println("Operation cancelled.");
            return;
        }

        boolean exists = pendingUsers.stream()
                .anyMatch(u -> u.user_id() == userId);

        if (!exists) {
            System.out.println("User ID not found in pending approvals.");
            return;
        }

        System.out.print(
                "Are you sure you want to reject User ID "
                        + userId + "? (Y/N): "
        );

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Operation cancelled.");
            return;
        }

        if (userDao.rejectUser(userId)) {

            activityLogDao.logAction(
                    currentAdmin.user_id(),
                    "ACCOUNT_MANAGEMENT",
                    "Admin " + currentAdmin.user_id()
                            + " rejected User " + userId + "."
            );

        }
    }

    private void updateUser(User currentAdmin) {
        List<User> users = userDao.getAllUser();
        displayUserTable(users, "SELECT USER TO UPDATE");

        if (users.isEmpty()) {
            return;
        }

        int userId = readIntInput("Enter selected ID to update (or 0 to cancel): ");
        if (userId == 0) {
            System.out.println(" -> Operation Cancelled.");
            return;
        }

        if (userId == currentAdmin.user_id()) {
            System.out.println(
                    " -> [WARNING] You cannot modify your own role or status."
            );
            return;
        }

        boolean exists = users.stream()
                .anyMatch(u -> u.user_id() == userId);

        if (!exists) {
            System.out.println("User ID not found.");
            return;
        }

        String newRole = readValidRole();
        if (newRole == null) {
            System.out.println(" ->Operation Cancelled.");
            return;
        }

        String newStatus = readValidStatus();
        if (newStatus == null) {
            System.out.println(" ->Operation Cancelled.");
            return;
        }

        if (userDao.updateUserAndStatus(userId, newRole, newStatus)) {
            activityLogDao.logAction(
                    currentAdmin.user_id(),
                    "ACCOUNT_MANAGEMENT",
                    "Admin " + currentAdmin.user_id() +
                            " updated User " + userId +
                            " role/status to " + newRole + "/" + newStatus + "."
            );
        }
    }


    private void updateUserInformation(User currentAdmin) {

        System.out.println("\n========== UPDATE USER INFORMATION ==========");

        // Display available users
        List<User> users = userDao.getAllUser();

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        System.out.println("\n==================== ALL REGISTERED USERS ====================");

        System.out.println("+------+-----------------+----------------------+---------------+--------------------+----------+");

        System.out.printf("| %-4s | %-15s | %-20s | %-13s | %-18s | %-8s |%n",
                "ID", "Username", "Name", "Contact", "Role", "Status");

        System.out.println("+------+-----------------+----------------------+---------------+--------------------+----------+");

        for (User user : users) {

            System.out.printf("| %-4d | %-15s | %-20s | %-13s | %-18s | %-8s |%n",
                    user.user_id(),
                    user.username(),
                    user.name(),
                    user.contact(),
                    user.role(),
                    user.status());
        }

        System.out.println("+------+-----------------+----------------------+---------------+--------------------+----------+");


        // Select user
        int userId = readIntInput("\nEnter User ID to update: ");

        User selectedUser = null;

        for (User user : users) {
            if (user.user_id() == userId) {
                selectedUser = user;
                break;
            }
        }

        if (selectedUser == null) {
            System.out.println("User ID not found.");
            return;
        }

        // Display selected account
        System.out.println("\n========== SELECTED USER ==========");
        System.out.println("User ID: " + selectedUser.user_id());
        System.out.println("Username: " + selectedUser.username());
        System.out.println("Full Name: " + selectedUser.name());
        System.out.println("Contact: " + selectedUser.contact());

        // Select information to update
        System.out.println("\n========== SELECT INFORMATION ==========");
        System.out.println("[1] Update Username");
        System.out.println("[2] Update Full Name");
        System.out.println("[3] Update Contact Number");
        System.out.println("[4] Back");

        System.out.print("Enter choice: ");
        String choice = scanner.nextLine().trim();

        String field;
        String newValue;

        switch (choice) {

            case "1":
                field = "username";
                System.out.print("Enter New Username: ");
                newValue = scanner.nextLine().trim();
                break;

            case "2":
                field = "name";
                System.out.print("Enter New Full Name: ");
                newValue = scanner.nextLine().trim();
                break;

            case "3":
                field = "contact";
                System.out.print("Enter New Contact Number: ");
                newValue = scanner.nextLine().trim();
                break;

            case "4":
                return;

            default:
                System.out.println("Invalid choice!");
                return;
        }

        // Confirm update
        System.out.print("\nConfirm changes? (Y/N): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("N")) {
            System.out.println("Update cancelled.");
            return;
        }

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Invalid confirmation. Update cancelled.");
            return;
        }

        // Update database
        if (userDao.updateUserInformation(
                userId, field, newValue)) {

            activityLogDao.logAction(
                    currentAdmin.user_id(),
                    "ACCOUNT_MANAGEMENT",
                    "Admin " + currentAdmin.user_id()
                            + " updated " + field
                            + " of user ID " + userId + "."
            );
        }
    }




    private void addNewUser(User currentAdmin) {

        String username;
        String name;
        String password;
        String contact;

        while (true) {

            System.out.println("\n========== ADD NEW USER ==========");

            System.out.print("Enter Username: ");
            username = scanner.nextLine().trim();

            System.out.print("Enter Full Name: ");
            name = scanner.nextLine().trim();

            System.out.print("Enter Password: ");
            password = scanner.nextLine();

            System.out.print("Enter Contact: ");
            contact = scanner.nextLine().trim();

            // Validate all fields
            StringBuilder errors = new StringBuilder();

            if (username.isBlank()) {
                errors.append("[!] Username is required.\n");
            } else if (username.matches(".*\\s.*")) {
                errors.append("[!] Username must not contain spaces.\n");
            }

            if (name.isBlank()) {
                errors.append("[!] Name is required.\n");
            } else if (!name.matches("[\\p{L}]+(?:[ .'-]+[\\p{L}]+)+")) {
                errors.append("[!] Enter a valid full name (first and last name).\n");
            }

            if (password.length() < 6) {
                errors.append("[!] Password must be at least 6 characters long.\n");
            } else if (password.matches(".*\\s.*")) {
                errors.append("[!] Password must not contain spaces.\n");
            }

            if (!contact.matches("[0-9]{11}")) {
                errors.append("[!] Contact number must contain exactly 11 digits.\n");
            }

            // Display all errors
            if (errors.length() > 0) {

                System.out.println("\n========== INPUT ERRORS ==========");
                System.out.print(errors);
                System.out.println("Please enter the information again.\n");

                continue;
            }

            break;
        }

        // Role selection
        String role = readValidRole();

        if (role == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        // Display user details
        System.out.println("\n========== USER DETAILS ==========");
        System.out.println("Username: " + username);
        System.out.println("Name: " + name);
        System.out.println("Contact: " + contact);
        System.out.println("Role: " + role);
        System.out.println("Status: APPROVED");

        // Confirmation
        while (true) {

            System.out.print("\nConfirm adding this user? (Y/N): ");
            String confirm = scanner.nextLine().trim();

            if (confirm.equalsIgnoreCase("Y")) {
                break;
            } else if (confirm.equalsIgnoreCase("N")) {
                System.out.println("Operation cancelled.");
                return;
            } else {
                System.out.println("Invalid input! Please enter Y or N.");
            }
        }

        // Save user
        if (userDao.addUser(username, name, password, contact, role)) {

            activityLogDao.logAction(
                    currentAdmin.user_id(),
                    "ACCOUNT_MANAGEMENT",
                    "Admin " + currentAdmin.user_id()
                            + " added new user: " + username
                            + " with role " + role + "."
            );
        }
    }



    private void deleteUser(User currentAdmin) {

        System.out.println("\n========== DELETE USER ACCOUNT ==========");

        List<User> users = userDao.getAllUser();

        displayUserTable(users, "REGISTERED USERS");

        if (users.isEmpty()) {
            return;
        }

        int userId = readIntInput(
                "Enter User ID to delete (or 0 to cancel): "
        );

        if (userId == 0) {
            System.out.println("Operation cancelled.");
            return;
        }

        if (userId == currentAdmin.user_id()) {
            System.out.println("You cannot delete your own active account.");
            return;
        }

        boolean exists = users.stream()
                .anyMatch(u -> u.user_id() == userId);

        if (!exists) {
            System.out.println("User ID not found.");
            return;
        }

        System.out.print(
                "Are you sure you want to delete User ID "
                        + userId + "? (Y/N): "
        );

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Operation cancelled.");
            return;
        }

        if (userDao.deleteUser(userId)) {

            activityLogDao.logAction(
                    currentAdmin.user_id(),
                    "ACCOUNT_MANAGEMENT",
                    "Admin " + currentAdmin.user_id()
                            + " deleted User ID " + userId + "."
            );
        }
    }


    private String readValidRole(){
        while(true) {
            System.out.print("Enter Role (ADMIN / STAFF / MAINTENANCE) [0 to cancel]: ");
            String role = scanner.nextLine().trim().toUpperCase();
                if (role.equals("0") || role.equals("CANCEL")) {
                    return null;
                }

                if (role.equals("ADMIN") || role.equals("STAFF") || role.equals("MAINTENANCE")) {
                    return role;
                }
                System.out.println(" ->[ERROR] Invalid Role.");
            }
        }


    private String readValidStatus() {
        while (true) {
            System.out.print("Enter Status (APPROVED / PENDING) [0 to cancel]: ");
            String status = scanner.nextLine().trim().toUpperCase();
            if (status.equals("0") || status.equals("CANCEL")) {
                return null;
            }

            if (status.equals("APPROVED") || status.equals("PENDING")) {
                return status;
            }

            System.out.println("-> [ERROR] Invalid status. Must be APPROVED or PENDING.");
        }
    }

    private int readIntInput(String prompt) {
         while (true) {
              System.out.print(prompt);
              String input = scanner.nextLine().trim();
              try {
                   return Integer.parseInt(input);
              } catch (NumberFormatException e) {
                   System.out.println("-> [ERROR] Please enter a valid numeric ID.");
              }
         }
    }


    private void manageLPGAssets(User currentAdmin) {

        boolean managing = true;

        while (managing) {
            System.out.println("\n+=========================+");
            System.out.println("|       MANAGE LPG        |");
            System.out.println("|         ASSETS          |");
            System.out.println("+=========================+");
            System.out.println("[1] View All Cylinders");
            System.out.println("[2] View Available Cylinders");
            System.out.println("[3] Add New Cylinder");
            System.out.println("[4] Retire Cylinder");
            System.out.println("[5] Back");
            System.out.println("=======================================");
            System.out.print("Enter Choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> viewAllCylinders();

                case "2" -> viewAvailableAssets();

                case "3" -> addNewCylinder(currentAdmin);

                case "4" -> retireCylinder(currentAdmin);

                case "5" -> {
                    managing = false;
                    System.out.println("Returning to Admin Dashboard...");
                }

                default -> System.out.println("Invalid Option!");
            }
        }
    }


    private void displayCylinderTable(List<Cylinder> cylinders, String title) {

        System.out.println("\n========== " + title + " ==========");

        if (cylinders.isEmpty()) {
            System.out.println("No cylinder records found.");
            return;
        }

        System.out.printf(
                "%-8s %-10s %-12s %-20s %-15s %-12s%n",
                "ID", "SIZE", "PRICE", "CONDITION",
                "STATUS", "CUSTOMER"
        );

        System.out.println("--------------------------------------------------------------------------");

        for (Cylinder c : cylinders) {

            String customer = c.customer_id() == null
                    ? "-"
                    : String.valueOf(c.customer_id());

            System.out.printf(
                    "%-8d %-10s ₱%-11.2f %-20s %-15s %-12s%n",
                    c.cylinder_id(),
                    c.size(),
                    c.price(),
                    c.condition(),
                    c.status(),
                    customer
            );
        }

        System.out.println("--------------------------------------------------------------------------");
    }


    private void viewAllCylinders() {

        List<Cylinder> cylinders = cylinderDao.getAllCylinders();

        displayCylinderTable(cylinders, "ALL LPG CYLINDERS");
    }


    private void viewAvailableAssets() {

        List<Cylinder> cylinders = cylinderDao.getAvailableCylinders();

        displayCylinderTable(cylinders, "AVAILABLE LPG CYLINDERS");
    }



    private void addNewCylinder(User admin) {

        System.out.println("\n========== ADD NEW CYLINDERS ==========");
        System.out.println("1. S1 - 7kg  - ₱600.00");
        System.out.println("2. S2 - 11kg - ₱850.00");
        System.out.println("3. S3 - 22kg - ₱1700.00");

        System.out.print("\nSelect Cylinder Size: ");
        String choice = scanner.nextLine().trim();

        String size;
        double price;

        switch (choice) {
            case "1":
                size = "S1";
                price = 600.00;
                break;

            case "2":
                size = "S2";
                price = 850.00;
                break;

            case "3":
                size = "S3";
                price = 1700.00;
                break;

            default:
                System.out.println("Invalid cylinder size!");
                return;
        }

        // Get quantity
        int quantity = readIntInput("Enter quantity to add: ");

        while (quantity <= 0) {
            System.out.println("Invalid quantity! Please enter a number greater than 0.");
            quantity = readIntInput("Enter quantity again: ");
        }

        // Calculate total value
        double totalCost = price * quantity;

        // Display confirmation
        System.out.println("\n========== CONFIRM ADD CYLINDERS ==========");
        System.out.println("Cylinder Size: " + size);
        System.out.printf("Price per Cylinder: ₱%.2f%n", price);
        System.out.println("Quantity: " + quantity);
        System.out.printf("Total Value: ₱%.2f%n", totalCost);

        System.out.print("\nConfirm adding these cylinders? (Y/N): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {

            if (cylinderDao.addCylinder(size, price, quantity)) {


                activityLogDao.logAction(
                        admin.user_id(),
                        "INVENTORY_MANAGEMENT",
                        "Added " + quantity + " " + size + " cylinder(s)."
                );

            } else {
                System.out.println("Failed to add cylinders.");
            }

        } else if (confirmation.equalsIgnoreCase("N")) {
            System.out.println("Operation cancelled.");

        } else {
            System.out.println("Invalid confirmation. Operation cancelled.");
        }
    }



    private void retireCylinder(User currentAdmin) {

        System.out.println("\n========== RETIRE CYLINDER ==========");

        List<Cylinder> cylinders = cylinderDao.getAllCylinders();

        displayCylinderTable(cylinders, "CURRENT INVENTORY");

        if (cylinders.isEmpty()) {
            return;
        }

        int cylinderId = readIntInput(
                "Enter Cylinder ID to retire (or 0 to cancel): "
        );

        if (cylinderId == 0) {
            System.out.println("Operation cancelled.");
            return;
        }

        boolean exists = cylinders.stream()
                .anyMatch(c -> c.cylinder_id() == cylinderId);

        if (!exists) {
            System.out.println("Cylinder ID not found.");
            return;
        }

        System.out.print(
                "Are you sure you want to retire Cylinder ID "
                        + cylinderId + "? (Y/N): "
        );

        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Operation cancelled.");
            return;
        }

        if (cylinderDao.retireCylinder(cylinderId)) {

            activityLogDao.logAction(
                    currentAdmin.user_id(),
                    "INVENTORY_MANAGEMENT",
                    "Admin retired Cylinder ID " + cylinderId + "."
            );
        }
    }
    private void viewTransactions() {

        List<Transaction> transactions = transactionDao.getAllTransactions();

        System.out.println("\n========== ALL TRANSACTIONS ==========");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.printf(
                "%-5s %-15s %-15s %-12s %-12s %-12s %-12s%n",
                "ID", "CUSTOMER", "TYPE",
                "AMOUNT", "DEPOSIT", "CREDIT", "EXCHANGE"
        );

        System.out.println(
                "-------------------------------------------------------------------------------------"
        );

        for (Transaction transaction : transactions) {

            System.out.printf(
                    "%-5d %-15s %-15s ₱%-11.2f ₱%-11.2f ₱%-11.2f %-12s%n",
                    transaction.transaction_id(),
                    transaction.customer_name(),
                    transaction.transaction_type(),
                    transaction.amount(),
                    transaction.deposit_amount(),
                    transaction.exchange_credit(),
                    transaction.exchangeType()
            );
        }

        System.out.println(
                "-------------------------------------------------------------------------------------"
        );

    }

    private void generateReports() {

        String sql = """
        SELECT
            transaction_type,
            COUNT(*) AS total_transactions,
            SUM(amount) AS total_amount,
            SUM(deposit_amount) AS total_deposits,
            SUM(exchange_credit) AS total_credits
        FROM transactions
        GROUP BY transaction_type
        ORDER BY transaction_type
        """;

        System.out.println("\n========== TRANSACTION SUMMARY REPORT ==========");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.printf(
                    "%-15s %-15s %-15s %-15s %-15s%n",
                    "TYPE", "COUNT", "AMOUNT",
                    "DEPOSITS", "CREDITS"
            );

            System.out.println("--------------------------------------------------------------------------");

            boolean hasRecords = false;

            while (rs.next()) {
                hasRecords = true;

                System.out.printf(
                        "%-15s %-15d ₱%-14.2f ₱%-14.2f ₱%-14.2f%n",
                        rs.getString("transaction_type"),
                        rs.getInt("total_transactions"),
                        rs.getDouble("total_amount"),
                        rs.getDouble("total_deposits"),
                        rs.getDouble("total_credits")
                );
            }

            if (!hasRecords) {
                System.out.println("No transaction records found.");
            }

            System.out.println("--------------------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }

}

