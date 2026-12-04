
package com.scc.dao;

import com.scc.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {

    // Register a new customer
    public boolean registerCustomer(String name, String contact, String address) {

        String sql = """
                INSERT INTO customers (name, contact, address)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, contact);
            pstmt.setString(3, address);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error registering customer: " + e.getMessage());
            return false;
        }
    }

    // Retrieve all registered customers
    public List<Customer> getAllCustomers() {

        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers ORDER BY customer_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("contact"),
                        rs.getString("address"),
                        rs.getDouble("deposit_balance"),
                        rs.getString("registration_date")
                );

                customers.add(customer);
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving customers: " + e.getMessage());
        }

        return customers;
    }

    // Retrieve customer using Customer ID
    public Customer getCustomerById(int customerId) {

        String sql = """
            SELECT * FROM customers
            WHERE customer_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("name"),
                            rs.getString("contact"),
                            rs.getString("address"),
                            rs.getDouble("deposit_balance"),
                            rs.getString("registration_date")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving customer: " + e.getMessage());
        }

        return null;
    }


    public boolean updateCustomerInformation(int customerId, String field, String newValue) {

        String column;

        switch (field.toLowerCase()) {

            case "name":
                column = "name";

                if (newValue == null ||
                        !newValue.trim().matches("[\\p{L}]+(?:[ .'-]+[\\p{L}]+)+")) {
                    System.out.println("Invalid name! Enter a valid full name (first and last name).");
                    return false;
                }

                newValue = newValue.trim().replaceAll("\\s+", " ");
                break;

            case "contact":
                column = "contact";

                if (newValue == null || !newValue.matches("[0-9]{11}")) {
                    System.out.println("Invalid contact! It must contain exactly 11 digits.");
                    return false;
                }
                break;

            case "address":
                column = "address";

                if (newValue == null || newValue.isBlank()) {
                    System.out.println("Address is required.");
                    return false;
                }

                newValue = newValue.trim();
                break;

            default:
                System.out.println("Invalid information field.");
                return false;
        }

        String sql = "UPDATE customers SET " + column + " = ? WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newValue);
            pstmt.setInt(2, customerId);

            int rowsUpdated = pstmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Customer information updated successfully!");
                return true;
            } else {
                System.out.println("Customer not found.");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Error updating customer information: " + e.getMessage());
            return false;
        }
    }

}
