package com.scc.dao;

import com.scc.model.Cylinder;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CylinderDao {
    // Insert initial inventory if the table is empty
    public void initializeInventory() {

        String sql = """
                INSERT INTO lpg_cylinders
                (size, price, condition, status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Check if inventory already exists
            String countSql = "SELECT COUNT(*) FROM lpg_cylinders";

            try (PreparedStatement countStmt = conn.prepareStatement(countSql);
                 ResultSet rs = countStmt.executeQuery()) {

                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }

            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                // S1 - 7kg (4 cylinders)
                for (int i = 0; i < 4; i++) {
                    pstmt.setString(1, "S1");
                    pstmt.setDouble(2, 600);
                    pstmt.setString(3, "GOOD");
                    pstmt.setString(4, "AVAILABLE");
                    pstmt.addBatch();
                }

                // S2 - 11kg (3 cylinders)
                for (int i = 0; i < 3; i++) {
                    pstmt.setString(1, "S2");
                    pstmt.setDouble(2, 850);
                    pstmt.setString(3, "GOOD");
                    pstmt.setString(4, "AVAILABLE");
                    pstmt.addBatch();
                }

                // S3 - 22kg (3 cylinders)
                for (int i = 0; i < 3; i++) {
                    pstmt.setString(1, "S3");
                    pstmt.setDouble(2, 1700);
                    pstmt.setString(3, "GOOD");
                    pstmt.setString(4, "AVAILABLE");
                    pstmt.addBatch();
                }

                pstmt.executeBatch();
                conn.commit();

                System.out.println("Initial inventory successfully added!");

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.err.println("Error initializing inventory: " + e.getMessage());
        }
    }

    // Retrieve available cylinders
    public List<Cylinder> getAvailableCylinders() {

        List<Cylinder> cylinders = new ArrayList<>();

        String sql = """
                SELECT * FROM lpg_cylinders
                WHERE status = 'AVAILABLE'
                ORDER BY cylinder_id ASC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Cylinder cylinder = new Cylinder(
                        rs.getInt("cylinder_id"),
                        (Integer) rs.getObject("customer_id"),
                        rs.getString("size"),
                        rs.getDouble("price"),
                        rs.getString("condition"),
                        rs.getString("status"),
                        rs.getDouble("deposit_paid")
                );

                cylinders.add(cylinder);
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving cylinders: " + e.getMessage());
        }

        return cylinders;
    }

    // Count available cylinders by size
    public int getAvailableCount(String size) {

        String sql = """
            SELECT COUNT(*)
            FROM lpg_cylinders
            WHERE size = ? AND status = 'AVAILABLE'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, size);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error counting available cylinders: " + e.getMessage());
        }

        return 0;
    }

    // Retrieve available cylinders by LPG size
    public List<Cylinder> getAvailableCylindersBySize(String size) {

        List<Cylinder> cylinders = new ArrayList<>();

        String sql = """
            SELECT * FROM lpg_cylinders
            WHERE size = ? AND status = 'AVAILABLE'
            AND condition = 'GOOD'
            ORDER BY cylinder_id ASC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, size);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    cylinders.add(new Cylinder(
                            rs.getInt("cylinder_id"),
                            (Integer) rs.getObject("customer_id"),
                            rs.getString("size"),
                            rs.getDouble("price"),
                            rs.getString("condition"),
                            rs.getString("status"),
                            rs.getDouble("deposit_paid")
                    ));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving cylinders by size: "
                    + e.getMessage());
        }

        return cylinders;
    }

    public List<Cylinder> getCustomerCylinders(int customerId) {

        List<Cylinder> cylinders = new ArrayList<>();

        String sql = """
            SELECT *
            FROM lpg_cylinders
            WHERE customer_id = ?
            AND status = 'DELIVERED'
            ORDER BY cylinder_id
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    cylinders.add(new Cylinder(
                            rs.getInt("cylinder_id"),
                            rs.getInt("customer_id"),
                            rs.getString("size"),
                            rs.getDouble("price"),
                            rs.getString("condition"),
                            rs.getString("status"),
                            rs.getDouble("deposit_paid")
                    ));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving customer cylinders: "
                    + e.getMessage());
        }

        return cylinders;
    }

    public List<Cylinder> getCylindersForMaintenance() {

        List<Cylinder> cylinders = new ArrayList<>();

        String sql = """
            SELECT *
            FROM lpg_cylinders
            WHERE condition = 'NEEDS MAINTENANCE'
              AND status = 'MAINTENANCE'
            ORDER BY cylinder_id ASC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                cylinders.add(new Cylinder(
                        rs.getInt("cylinder_id"),
                        (Integer) rs.getObject("customer_id"),
                        rs.getString("size"),
                        rs.getDouble("price"),
                        rs.getString("condition"),
                        rs.getString("status"),
                        rs.getDouble("deposit_paid")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving maintenance cylinders: " + e.getMessage());
        }

        return cylinders;
    }


    public List<Cylinder> getCylindersForRefilling() {

        List<Cylinder> cylinders = new ArrayList<>();

        String sql = """
        SELECT *
        FROM lpg_cylinders
        WHERE status = 'FOR REFILLING'
          AND condition = 'GOOD'
        ORDER BY cylinder_id ASC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                cylinders.add(new Cylinder(
                        rs.getInt("cylinder_id"),
                        (Integer) rs.getObject("customer_id"),
                        rs.getString("size"),
                        rs.getDouble("price"),
                        rs.getString("condition"),
                        rs.getString("status"),
                        rs.getDouble("deposit_paid")
                ));
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error retrieving cylinders for refilling: " + e.getMessage()
            );
        }

        return cylinders;
    }



    public boolean updateCylinderMaintenanceStatus(
            int cylinderId,
            String condition,
            String status) {

        String sql = """
            UPDATE lpg_cylinders
            SET condition = ?, status = ?
            WHERE cylinder_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, condition);
            pstmt.setString(2, status);
            pstmt.setInt(3, cylinderId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating cylinder: " + e.getMessage());
            return false;
        }
    }

    public boolean releaseCylinder(int cylinderId) {

        String sql = """
            UPDATE lpg_cylinders
            SET status = 'AVAILABLE'
            WHERE cylinder_id = ?
              AND condition = 'GOOD'
              AND status = 'MAINTENANCE'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cylinderId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error releasing cylinder: " + e.getMessage());
            return false;
        }
    }

    public List<Cylinder> getCylindersForRelease() {

        List<Cylinder> cylinders = new ArrayList<>();

        String sql = """
            SELECT *
            FROM lpg_cylinders
            WHERE condition = 'GOOD'
              AND status = 'MAINTENANCE'
            ORDER BY cylinder_id ASC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                cylinders.add(new Cylinder(
                        rs.getInt("cylinder_id"),
                        (Integer) rs.getObject("customer_id"),
                        rs.getString("size"),
                        rs.getDouble("price"),
                        rs.getString("condition"),
                        rs.getString("status"),
                        rs.getDouble("deposit_paid")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving cylinders for release: " + e.getMessage());
        }

        return cylinders;
    }


    public List<Cylinder> getAllCylinders() {

        List<Cylinder> cylinders = new ArrayList<>();

        String sql = """
        SELECT *
        FROM lpg_cylinders
        ORDER BY cylinder_id ASC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                cylinders.add(new Cylinder(
                        rs.getInt("cylinder_id"),
                        (Integer) rs.getObject("customer_id"),
                        rs.getString("size"),
                        rs.getDouble("price"),
                        rs.getString("condition"),
                        rs.getString("status"),
                        rs.getDouble("deposit_paid")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving inventory: " + e.getMessage());
        }

        return cylinders;
    }



    public boolean addCylinder(String size, double price, int quantity) {

        // Validate quantity
        if (quantity <= 0) {
            System.out.println("Invalid quantity. Must be greater than 0.");
            return false;
        }

        String sql = """
        INSERT INTO lpg_cylinders
        (size, price, condition, status, deposit_paid)
        VALUES (?, ?, 'GOOD', 'AVAILABLE', 0)
        """;

        // Validate size and corresponding price
        double expectedPrice;

        switch (size.toUpperCase()) {
            case "S1" -> expectedPrice = 600;
            case "S2" -> expectedPrice = 850;
            case "S3" -> expectedPrice = 1700;
            default -> {
                System.out.println("Invalid cylinder size.");
                return false;
            }
        }

        if (price != expectedPrice) {
            System.out.println("Invalid price for selected cylinder size.");
            return false;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                // Add one insert operation for every cylinder
                for (int i = 0; i < quantity; i++) {

                    pstmt.setString(1, size.toUpperCase());
                    pstmt.setDouble(2, price);

                    pstmt.addBatch();
                }

                // Execute all insert operations
                pstmt.executeBatch();

                conn.commit();

                System.out.println(quantity + " LPG cylinder(s) added successfully!");

                return true;

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.err.println("Error adding cylinders: " + e.getMessage());
            return false;
        }
    }



    public boolean retireCylinder(int cylinderId) {

        String sql = """
        UPDATE lpg_cylinders
        SET status = 'RETIRED'
        WHERE cylinder_id = ?
          AND status = 'AVAILABLE'
          AND condition = 'GOOD'
          AND customer_id IS NULL
          AND deposit_paid = 0
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cylinderId);

            int rowsUpdated = pstmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Cylinder retired successfully.");
                return true;
            }

            System.out.println(
                    "Cylinder cannot be retired. It may be delivered, "
                            + "under maintenance, or already retired."
            );

        } catch (SQLException e) {
            System.err.println("Error retiring cylinder: " + e.getMessage());
        }

        return false;
    }

}