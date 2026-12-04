package com.scc.ui;

import com.scc.dao.UserDao;
import com.scc.model.User;

import java.util.Scanner;
import com.scc.dao.ActivityLogDao;

public class Authentication {

    private final UserDao userDao;
    private final ActivityLogDao activityLogDao = new ActivityLogDao();
    private Scanner sc;

    public Authentication(UserDao userDao, Scanner sc) {
        this.userDao = userDao;
        this.sc = sc;
    }

    public void start() {

        while (true) {

            System.out.println("+=========================================+");
            System.out.println("|  LPG Cylinder Exchange and Distribution |");
            System.out.println("|           Management System             |");
            System.out.println("+=========================================+");
            System.out.println("[1] Login");
            System.out.println("[2] Register");
            System.out.println("[3] Exit");
            System.out.println("+=========================================+");

            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {

                case "1":
                    handleLogin();
                    break;

                case "2":
                    handleRegistration();
                    break;

                case "3":
                    System.out.println("Exiting the System");
                    return;

                default:
                    System.out.println("Invalid option! Please enter 1, 2, or 3.");
            }
        }
    }

    // REGISTRATION

    private void handleRegistration() {

        String user;
        String name;
        String password;
        String contact;

        while (true) {

            System.out.println("\n========== USER REGISTRATION ==========");

            System.out.print("Enter Username: ");
            user = sc.nextLine().trim();

            System.out.print("Enter Name: ");
            name = sc.nextLine().trim();

            System.out.print("Enter Password: ");
            password = sc.nextLine();

            System.out.print("Enter Contact No.: ");
            contact = sc.nextLine().trim();

            // Check all fields
            StringBuilder errors = new StringBuilder();

            if (user.isBlank()) {
                errors.append("[!] Username is required.\n");
            } else if (user.matches(".*\\s.*")) {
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

            // Display all errors together
            if (errors.length() > 0) {

                System.out.println("\n========== REGISTRATION ERRORS ==========");
                System.out.print(errors);
                System.out.println("Please enter your information again.\n");

                continue;
            }

            break;
        }

        // Role selection
        String role = null;

        while (role == null) {

            System.out.print("Select role: [1] ADMIN | [2] STAFF | [3] MAINTENANCE");
            System.out.print("\nEnter your choice: ");

            String roleInput = sc.nextLine().trim();

            switch (roleInput) {
                case "1" -> role = "ADMIN";
                case "2" -> role = "STAFF";
                case "3" -> role = "MAINTENANCE";
                default -> System.out.println(
                        "Invalid role selection! Please enter 1, 2, or 3."
                );
            }
        }

        userDao.registerUser(user, name, password, contact, role);
    }


    // LOGIN
    private void handleLogin() {

        System.out.println("\n========== USER LOGIN ==========");

        System.out.print("Enter Username: ");
        String username = sc.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        User user = userDao.login(username, password);

        if (user != null) {

            // Record successful login
            activityLogDao.logAction(
                    user.user_id(),
                    "LOGIN",
                    "User " + user.username()
                            + " (ID: " + user.user_id() + ") logged in."
            );

            System.out.println("\nWELCOME: " + user.name()
                    + " | ROLE: " + user.role());

            switch (user.role()) {

                case "ADMIN" ->
                        new AdminMenu(userDao, sc).display(user);

                case "STAFF" ->
                        new StaffMenu(userDao, sc).display(user);

                case "MAINTENANCE" ->
                        new MaintenanceMenu(userDao, sc).display(user);

                default ->
                        System.out.println("Account roles not found!");
            }
        }
    }
}