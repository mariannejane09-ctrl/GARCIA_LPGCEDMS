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
        String insertSql = "INSERT INTO users(username, name, password, contact, role, status) VALUES('admin', 'admin', 'admin123', '12345678', 'ADMIN', 'APPROVED')";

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

    public boolean registerUser(String username, String name, String password, String contact, String role) {

        String sql = "INSERT INTO users(username, name, password, contact, role, status) VALUES (?, ?, ?, ?, ?, 'PENDING')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, name);
            pstmt.setString(3, password);
            pstmt.setString(4, contact);
            pstmt.setString(5, role.toUpperCase());
            pstmt.executeUpdate();
            System.out.println("\nSuccessful Registration! Waiting for Approval\n");
            return true;

        } catch (SQLException e) {
            System.err.println("Failed: " + e.getMessage());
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

        if (username.isBlank() || name.isBlank()
                || password.isBlank() || contact.isBlank()) {
            System.out.println("All fields are required.");
            return false;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Check if username already exists
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setString(1, username);

                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        System.out.println("Username already exists.");
                        return false;
                    }
                }
            }

            // Insert new Admin-created account
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, name);
                pstmt.setString(3, password);
                pstmt.setString(4, contact);
                pstmt.setString(5, role.toUpperCase());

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



}



