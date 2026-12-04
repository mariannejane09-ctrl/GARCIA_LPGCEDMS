package com.scc.dao;

import com.scc.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UserDao {

    public UserDao() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            defaultAdminGenerator(conn);
        } catch (SQLException e) {
            System.err.println("Error seeding default admin: " + e.getMessage());
        }
    }

    public void defaultAdminGenerator(Connection conn) {
        String checkSql = "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";
        String insertSql = "INSERT INTO users(username, name, password, contact, role, status) VALUES('admin', 'admin', 'admin123', '12345678999', 'ADMIN', 'APPROVED')";

        try (Statement stat = conn.createStatement();
             ResultSet rs = stat.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stat.executeUpdate(insertSql);
                System.out.println("-> Default Admin created (Username: admin | Password: admin123)");
            }
        } catch (SQLException e) {
            System.err.println("Error seeding default admin: " + e.getMessage());
        }
    }


    public boolean registerUser(
            String username,
            String name,
            String password,
            String contact,
            String role) {

        // Validate all fields
        if (!isValidName(name)) {
            System.out.println("Invalid name. Please enter your first and last name.");
            return false;
        }

        if (!isValidUsername(username)) {
            System.out.println("Username cannot be empty or contain spaces.");
            return false;
        }

        if (!isValidPassword(password)) {
            System.out.println("Password must be at least 6 characters and contain no spaces.");
            return false;
        }

        if (!isValidContact(contact)) {
            System.out.println("Contact number must contain exactly 11 digits.");
            return false;
        }

        if (!isValidRole(role)) {
            System.out.println("Invalid user role.");
            return false;
        }

        String sql = """
        INSERT INTO users
        (username, name, password, contact, role, status)
        VALUES (?, ?, ?, ?, ?, 'PENDING')
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim());
            pstmt.setString(2, name.trim().replaceAll("\\s+", " "));
            pstmt.setString(3, password);
            pstmt.setString(4, contact.trim());
            pstmt.setString(5, role.toUpperCase(Locale.ROOT));

            pstmt.executeUpdate();

            System.out.println("\nSuccessful Registration! Waiting for Approval\n");
            return true;

        } catch (SQLException e) {
            System.err.println("Failed to register user: " + e.getMessage());
            return false;
        }
    }


    public User login(String username, String password) {
        String sql = "SELECT user_id, username, name, password, contact, role, status FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString("status");
                    if ("PENDING".equalsIgnoreCase(status)) {
                        System.out.println(" - > Account is pending, waiting for Approval");
                        return null;
                    }
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("name"),
                            rs.getString("password"),
                            rs.getString("contact"),
                            rs.getString("role"),
                            status
                    );
                } else {
                    System.out.println(" - > Invalid username or password");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during login: " + e.getMessage());
        }
        return null;
    }

    public List<User> getAllUser() {
        List<User> usersList = new ArrayList<>();
        String sql = "SELECT user_id, username, name, password, contact, role, status FROM users";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                usersList.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("name"),
                        rs.getString("password"),
                        rs.getString("contact"),
                        rs.getString("role"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching all users: " + e.getMessage());
        }
        return usersList;
    }


    public List<User> getPendingUser() {
        List<User> pendingList = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE status = 'PENDING'";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                pendingList.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("name"),
                        rs.getString("password"),
                        rs.getString("contact"),
                        rs.getString("role"),
                        rs.getString("status")
                ));
            }

        } catch (Exception e) {
            System.out.println("Error fetching all users: " + e.getMessage());
        }

        return pendingList;
    }

    public boolean approveUser(int userId) {
        String sql = "UPDATE users SET status = 'APPROVED' WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            int rowsUpdated = pstmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println(" -> User ID: " + userId + " approved successfully!");
                return true;
            } else {
                System.out.println("-> ID not found");
            }
        } catch (Exception e) {
            System.out.println("Error approving all users: " + e.getMessage());
        }

        return false;
    }

    public boolean updateUserAndStatus(int userId, String newRoles, String newStatus) {

        if (!isValidRole(newRoles)) {
            System.out.println("Invalid user role.");
            return false;
        }

        if (!isValidStatus(newStatus)) {
            System.out.println("Invalid user status.");
            return false;
        }

        String sql = "UPDATE users SET role = ?, status = ? WHERE user_id = ?";

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newRoles.toUpperCase());
            pstmt.setString(2, newStatus.toUpperCase());
            pstmt.setInt(3, userId);

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println(" -> User ID: " + userId + " updated successfully!");
                return true;
            } else {
                System.out.println(" -> User ID not found.");
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
        }
        return false;
    }



    public boolean addUser(
            String username,
            String name,
            String password,
            String contact,
            String role) {

        // Validate all fields
        if (!isValidName(name)) {
            System.out.println("Invalid name. Please enter your first and last name.");
            return false;
        }

        if (!isValidUsername(username)) {
            System.out.println("Username cannot be empty or contain spaces.");
            return false;
        }

        if (!isValidPassword(password)) {
            System.out.println("Password must be at least 6 characters and contain no spaces.");
            return false;
        }

        if (!isValidContact(contact)) {
            System.out.println("Contact number must contain exactly 11 digits.");
            return false;
        }

        if (!isValidRole(role)) {
            System.out.println("Invalid user role.");
            return false;
        }

        String checkSql = """
        SELECT COUNT(*)
        FROM users
        WHERE username = ?
        """;

        String insertSql = """
        INSERT INTO users
        (username, name, password, contact, role, status)
        VALUES (?, ?, ?, ?, ?, 'APPROVED')
        """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Check duplicate username
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {

                check.setString(1, username.trim());

                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        System.out.println("Username already exists.");
                        return false;
                    }
                }
            }

            // Insert new account
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {

                pstmt.setString(1, username.trim());
                pstmt.setString(2, name.trim().replaceAll("\\s+", " "));
                pstmt.setString(3, password);
                pstmt.setString(4, contact.trim());
                pstmt.setString(5, role.toUpperCase(Locale.ROOT));

                pstmt.executeUpdate();

                System.out.println("New user added successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
            return false;
        }
    }



    public boolean deleteUser(int userId) {

        String checkSql = """
        SELECT role
        FROM users
        WHERE user_id = ?
        """;

        String countAdminSql = """
        SELECT COUNT(*)
        FROM users
        WHERE role = 'ADMIN'
        """;

        String deleteSql = """
        DELETE FROM users
        WHERE user_id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Check if user exists and retrieve role
            String role;

            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setInt(1, userId);

                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("User ID not found.");
                        return false;
                    }

                    role = rs.getString("role");
                }
            }

            // Prevent deletion of the last Admin account
            if ("ADMIN".equalsIgnoreCase(role)) {
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(countAdminSql)) {

                    if (rs.next() && rs.getInt(1) <= 1) {
                        System.out.println(
                                "Cannot delete the last Admin account."
                        );
                        return false;
                    }
                }
            }

            // Delete selected account
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setInt(1, userId);

                int rowsDeleted = pstmt.executeUpdate();

                if (rowsDeleted > 0) {
                    System.out.println("User account deleted successfully!");
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println(
                    "Unable to delete user. The account may have existing records: "
                            + e.getMessage()
            );
        }

        return false;
    }


    private boolean isValidName(String name) {

        if (name == null || name.isBlank()) {
            return false;
        }

        String cleanedName = name.trim().replaceAll("\\s+", " ");

        // At least two name parts
        String[] parts = cleanedName.split(" ");

        // Allow letters, spaces, periods, apostrophes, and hyphens
        return parts.length >= 2
                && cleanedName.matches("[\\p{L}][\\p{L} .'-]*[\\p{L}]");
    }

    private boolean isValidUsername(String username) {

        return username != null
                && !username.isBlank()
                && !username.matches(".*\\s.*");
    }

    private boolean isValidPassword(String password) {

        return password != null
                && password.length() >= 6
                && !password.matches(".*\\s.*");
    }

    private boolean isValidContact(String contact) {

        return contact != null
                && contact.matches("[0-9]{11}");
    }

    private boolean isValidRole(String role) {

        return role != null &&
                (
                        role.equalsIgnoreCase("ADMIN")
                                || role.equalsIgnoreCase("STAFF")
                                || role.equalsIgnoreCase("MAINTENANCE")
                );
    }

    private boolean isValidStatus(String status) {

        return status != null &&
                (
                        status.equalsIgnoreCase("APPROVED")
                                || status.equalsIgnoreCase("PENDING")
                );
    }


    public boolean updateUserInformation(int userId, String field, String newValue) {

        String column;

        // Only allow these three fields to be updated
        switch (field.toLowerCase()) {
            case "username":
                column = "username";

                if (!isValidUsername(newValue)) {
                    System.out.println("Invalid username! It must not be empty or contain spaces.");
                    return false;
                }

                // Check if another account already uses this username
                String checkSql = """
                SELECT user_id FROM users
                WHERE username = ? AND user_id != ?
                """;

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

                    checkStmt.setString(1, newValue);
                    checkStmt.setInt(2, userId);

                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (rs.next()) {
                            System.out.println("Username already exists!");
                            return false;
                        }
                    }

                } catch (SQLException e) {
                    System.out.println("Error checking username: " + e.getMessage());
                    return false;
                }
                break;

            case "name":
                column = "name";

                if (!isValidName(newValue)) {
                    System.out.println("Invalid name! Enter a valid full name (first and last name).");
                    return false;
                }
                newValue = newValue.trim().replaceAll("\\s+", " ");
                break;

            case "contact":
                column = "contact";

                if (!isValidContact(newValue)) {
                    System.out.println("Invalid contact! It must contain exactly 11 digits.");
                    return false;
                }
                break;

            default:
                System.out.println("Invalid information field.");
                return false;
        }

        String sql = "UPDATE users SET " + column + " = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newValue);
            pstmt.setInt(2, userId);

            int rowsUpdated = pstmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("User information updated successfully!");
                return true;
            } else {
                System.out.println("User not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error updating user information: " + e.getMessage());
            return false;
        }
    }


}



