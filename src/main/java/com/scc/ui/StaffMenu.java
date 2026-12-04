package com.scc.ui;

import com.scc.dao.*;
import com.scc.model.User;

import java.util.Scanner;

import com.scc.dao.CylinderDao;
import com.scc.dao.TransactionDao;
import com.scc.model.Cylinder;
import com.scc.model.Customer;
import com.scc.dao.CustomerDao;
import com.scc.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class StaffMenu {
    private final UserDao userDao;
    private final ActivityLogDao activityLogDao = new ActivityLogDao();
    private final CustomerDao customerDao = new CustomerDao();
    private final CylinderDao cylinderDao = new CylinderDao();
    private final TransactionDao transactionDao = new TransactionDao();

    private final Scanner scanner;

    public StaffMenu(UserDao userDao, Scanner scanner){
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void display (User staff){
        boolean loggedIn = true;
        while(loggedIn) {
            System.out.println("\n+=========================+");
            System.out.println("|     STAFF DASHBOARD     |");
            System.out.println("+=========================+");
            System.out.println("[1] Register Customer");
            System.out.println("[2] View Customers");
            System.out.println("[3] Update Customer Information");
            System.out.println("[4] Process LPG Sale");
            System.out.println("[5] Exchange Cylinder");
            System.out.println("[6] Return Cylinder");
            System.out.println("[7] View Transactions");
            System.out.println("[8] Logout");
            System.out.println("===========================");
            System.out.print("Enter Choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    registerCustomer(staff);
                    break;

                case "2":
                    viewCustomers();
                    break;

                case "3":
                    updateCustomerInformation(staff);
                    break;

                case "4":
                    processLpgSale(staff);
                    break;

                case "5":
                    exchangeCylinder(staff);
                    break;

                case "6":
                    returnCylinder(staff);
                    break;

                case "7":
                    viewTransactions();
                    break;

                case "8":
                    activityLogDao.logAction(
                            staff.user_id(),
                            "LOGOUT",
                            "User " + staff.username() + " (ID: " + staff.user_id() + ") logged out."
                    );
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }


        }
    }


    private void registerCustomer(User staff) {

        String name;
        String contact;
        String address;

        while (true) {

            System.out.println("\n========== REGISTER CUSTOMER ==========");

            System.out.print("Enter Customer Name: ");
            name = scanner.nextLine().trim();

            System.out.print("Enter Contact Number: ");
            contact = scanner.nextLine().trim();

            System.out.print("Enter Address: ");
            address = scanner.nextLine().trim();

            // Validate all fields
            StringBuilder errors = new StringBuilder();

            if (name.isBlank()) {
                errors.append("[!] Customer name is required.\n");
            } else if (!name.matches("[\\p{L}]+(?:[ .'-]+[\\p{L}]+)+")) {
                errors.append("[!] Enter a valid full name (first and last name).\n");
            }

            if (!contact.matches("[0-9]{11}")) {
                errors.append("[!] Contact number must contain exactly 11 digits.\n");
            }

            if (address.isBlank()) {
                errors.append("[!] Address is required.\n");
            }

            // Display all errors together
            if (errors.length() > 0) {

                System.out.println("\n========== REGISTRATION ERRORS ==========");
                System.out.print(errors);
                System.out.println("Please enter the customer information again.\n");

                continue;
            }

            break;
        }

        // Display customer details
        System.out.println("\n========== CUSTOMER DETAILS ==========");
        System.out.println("Name: " + name);
        System.out.println("Contact: " + contact);
        System.out.println("Address: " + address);

        // Confirmation
        while (true) {

            System.out.print("\nConfirm customer registration? (Y/N): ");
            String confirm = scanner.nextLine().trim();

            if (confirm.equalsIgnoreCase("Y")) {
                break;
            } else if (confirm.equalsIgnoreCase("N")) {
                System.out.println("Customer registration cancelled.");
                return;
            } else {
                System.out.println("Invalid input! Please enter Y or N.");
            }
        }

        // Save customer
        boolean success = customerDao.registerCustomer(name, contact, address);

        if (success) {

            System.out.println("\nCustomer successfully registered!");

            activityLogDao.logAction(
                    staff.user_id(),
                    "CUSTOMER_REGISTRATION",
                    "Staff " + staff.user_id()
                            + " registered customer " + name + "."
            );

        } else {
            System.out.println("\nFailed to register customer.");
        }
    }


    private void viewCustomers() {


        System.out.println("\n==================== REGISTERED CUSTOMERS ====================");

        List<Customer> customers = customerDao.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No registered customers found.");
            return;
        }

        System.out.println("+------+----------------------+---------------+---------------------------+-----------------+");

        System.out.printf("| %-4s | %-20s | %-13s | %-25s | %-15s |%n",
                "ID", "NAME", "CONTACT", "ADDRESS", "DEPOSIT");

        System.out.println("+------+----------------------+---------------+---------------------------+-----------------+");

        for (Customer customer : customers) {

            System.out.printf("| %-4d | %-20.20s | %-13s | %-25.25s | ₱%-14.2f |%n",
                    customer.customer_id(),
                    customer.name(),
                    customer.contact(),
                    customer.address(),
                    customer.deposit_balance());
        }

        System.out.println("+------+----------------------+---------------+---------------------------+-----------------+");

    }


    private void processLpgSale(User staff) {

        // 1. Select customer
        List<Customer> customers = customerDao.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No registered customers found.");
            return;
        }


        System.out.println("\n========== SELECT CUSTOMER ==========");

        System.out.println("+------+----------------------+---------------+");

        System.out.printf("| %-4s | %-20s | %-13s |%n",
                "ID", "NAME", "CONTACT");

        System.out.println("+------+----------------------+---------------+");

        for (Customer customer : customers) {

            System.out.printf("| %-4d | %-20.20s | %-13s |%n",
                    customer.customer_id(),
                    customer.name(),
                    customer.contact());
        }

        System.out.println("+------+----------------------+---------------+");


        System.out.print("\nEnter Customer ID: ");
        String input = scanner.nextLine().trim();

        int customerId;

        try {
            customerId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Customer ID.");
            return;
        }

        Customer customer = customerDao.getCustomerById(customerId);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        // 2. Select LPG quantities
        String[] sizes = {"S1", "S2", "S3"};

        List<Integer> cylinderIds = new ArrayList<>();

        double lpgTotal = 0;
        int totalQuantity = 0;

        System.out.println("\n========== LPG QUANTITY SELECTION ==========");

        for (String size : sizes) {

            List<Cylinder> available =
                    cylinderDao.getAvailableCylindersBySize(size);

            if (available.isEmpty()) {
                System.out.println("\n" + size + " - No available stock.");
                continue;
            }

            Cylinder sample = available.get(0);

            System.out.printf(
                    "\n%s | Price: ₱%.2f | Available: %d%n",
                    size,
                    sample.price(),
                    available.size()
            );

            System.out.print("Enter quantity (0 to skip): ");

            String quantityInput = scanner.nextLine().trim();

            int quantity;

            try {
                quantity = Integer.parseInt(quantityInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid quantity. Sale cancelled.");
                return;
            }

            if (quantity < 0 || quantity > available.size()) {
                System.out.println("Invalid quantity. Sale cancelled.");
                return;
            }

            for (int i = 0; i < quantity; i++) {

                Cylinder selected = available.get(i);

                cylinderIds.add(selected.cylinder_id());
                lpgTotal += selected.price();
            }

            totalQuantity += quantity;
        }

        if (totalQuantity == 0) {
            System.out.println("No cylinders selected. Sale cancelled.");
            return;
        }

        // 3. Calculate total
        double depositTotal = totalQuantity * 300;
        double totalAmount = lpgTotal + depositTotal;

        // 4. Display summary
        System.out.println("\n========== SALE SUMMARY ==========");
        System.out.println("Customer: " + customer.name());
        System.out.println("Total Cylinders: " + totalQuantity);

        System.out.printf("LPG Total: ₱%.2f%n", lpgTotal);
        System.out.printf("Cylinder Deposit: ₱%.2f%n", depositTotal);
        System.out.printf("TOTAL AMOUNT: ₱%.2f%n", totalAmount);

        // 5. Confirm sale
        System.out.print("\nConfirm sale? (Y/N): ");
        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Sale cancelled.");
            return;
        }

        // 6. Process sale
        transactionDao.processSale(
                customerId,
                staff.user_id(),
                cylinderIds
        );


    }



    private void viewTransactions() {

        List<Transaction> transactions =
                transactionDao.getAllTransactions();

        if (transactions.isEmpty()) {
            System.out.println("\nNo transactions found.");
            return;
        }

        System.out.println("\n================ TRANSACTION HISTORY ================");

        System.out.printf(
                "%-5s %-16s %-12s %-14s %-12s %-10s%n",
                "ID",
                "CUSTOMER",
                "TYPE",
                "EXCHANGE",
                "AMOUNT",
                "DEPOSIT"
        );

        System.out.println(
                "-------------------------------------------------------------------------------"
        );

        for (Transaction transaction : transactions) {

            System.out.printf(
                    "%-5d %-16.16s %-12s %-14s ₱%-11.2f ₱%-9.2f%n",
                    transaction.transaction_id(),
                    transaction.customer_name(),
                    transaction.transaction_type(),
                    transaction.exchangeType(),
                    transaction.amount(),
                    transaction.deposit_amount()
            );
        }

        System.out.println(
                "-------------------------------------------------------------------------------"
        );
    }




    private void exchangeBusinessCylinder(User staff) {

        CustomerDao customerDao = new CustomerDao();

        System.out.println("\n========== EXCHANGE CYLINDER ==========");

        // STEP 1: Display registered customers

        List<Customer> customers = customerDao.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers registered.");
            return;
        }

        System.out.println("\nREGISTERED CUSTOMERS");

        for (Customer customer : customers) {
            System.out.printf(
                    "ID: %d | Name: %s%n",
                    customer.customer_id(),
                    customer.name()
            );
        }

        // STEP 2: Select customer

        System.out.print("\nEnter Customer ID: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid customer ID.");
            scanner.nextLine();
            return;
        }

        int customerId = scanner.nextInt();
        scanner.nextLine();

        Customer customer = customerDao.getCustomerById(customerId);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        // STEP 3: Display customer's existing cylinders

        List<Cylinder> cylinders =
                cylinderDao.getCustomerCylinders(customerId);

        if (cylinders.isEmpty()) {
            System.out.println("This customer has no cylinders to exchange.");
            return;
        }

        System.out.println("\nCUSTOMER CYLINDERS");

        for (Cylinder cylinder : cylinders) {
            System.out.printf(
                    "ID: %d | Size: %s | Condition: %s%n",
                    cylinder.cylinder_id(),
                    cylinder.size(),
                    cylinder.condition()
            );
        }

        // STEP 4: Select old cylinder

        System.out.print("\nEnter Cylinder ID to exchange: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid cylinder ID.");
            scanner.nextLine();
            return;
        }

        int oldCylinderId = scanner.nextInt();
        scanner.nextLine();

        Cylinder oldCylinder = null;

        for (Cylinder cylinder : cylinders) {
            if (cylinder.cylinder_id() == oldCylinderId) {
                oldCylinder = cylinder;
                break;
            }
        }

        if (oldCylinder == null) {
            System.out.println("Cylinder does not belong to this customer.");
            return;
        }

        // STEP 5: Check returned cylinder condition

        System.out.println("\n========== CYLINDER CONDITION ==========");
        System.out.println("1. GOOD");
        System.out.println("2. NEEDS MAINTENANCE");

        System.out.print("Select returned cylinder condition: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid selection.");
            scanner.nextLine();
            return;
        }

        int conditionChoice = scanner.nextInt();
        scanner.nextLine();

        String returnedCondition;

        if (conditionChoice == 1) {
            returnedCondition = "GOOD";
        } else if (conditionChoice == 2) {
            returnedCondition = "NEEDS MAINTENANCE";
        } else {
            System.out.println("Invalid condition selection.");
            return;
        }

        // STEP 5: Display ALL replacement sizes

        String[] sizes = {"S1", "S2", "S3"};

        System.out.println("\nAVAILABLE REPLACEMENT SIZES");

        for (String size : sizes) {

            List<Cylinder> available =
                    cylinderDao.getAvailableCylindersBySize(size);

            double price = switch (size) {
                case "S1" -> 600.00;
                case "S2" -> 850.00;
                case "S3" -> 1700.00;
                default -> 0.00;
            };

            System.out.printf(
                    "%s | Price: ₱%.2f | Available: %d%n",
                    size,
                    price,
                    available.size()
            );
        }

        // STEP 6: Select replacement size
        // Different sizes are allowed!

        System.out.print("\nEnter replacement size (S1/S2/S3): ");

        String newSize = scanner.nextLine().trim().toUpperCase();

        if (!newSize.equals("S1") &&
                !newSize.equals("S2") &&
                !newSize.equals("S3")) {

            System.out.println("Invalid cylinder size.");
            return;
        }

        // No comparison with oldCylinder.size() is needed.

        List<Cylinder> replacements =
                cylinderDao.getAvailableCylindersBySize(newSize);

        if (replacements.isEmpty()) {
            System.out.println("No available cylinders for this size.");
            return;
        }

        Cylinder newCylinder = replacements.get(0);

        // STEP 7: Calculate payment
        // Exchange credit is always ₱100.

        double exchangeCredit = 100.00;

        double finalAmount =
                newCylinder.price() - exchangeCredit;

        // STEP 8: Display exchange summary

        System.out.println("\n========== EXCHANGE SUMMARY ==========");

        System.out.println("Customer: " + customer.name());

        System.out.println(
                "Old Cylinder ID: " + oldCylinder.cylinder_id()
        );

        System.out.println(
                "Old Cylinder Size: " + oldCylinder.size()
        );

        System.out.println(
                "Replacement Cylinder ID: " + newCylinder.cylinder_id()
        );

        System.out.println(
                "Replacement Size: " + newCylinder.size()
        );

        System.out.printf(
                "Replacement Price: ₱%.2f%n",
                newCylinder.price()
        );

        System.out.printf(
                "Exchange Credit: -₱%.2f%n",
                exchangeCredit
        );

        System.out.println("--------------------------------------");

        System.out.printf(
                "AMOUNT TO PAY: ₱%.2f%n",
                finalAmount
        );

        System.out.println("Additional Deposit: ₱0.00");

        // STEP 9: Confirm exchange

        System.out.print("\nConfirm exchange? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Exchange cancelled.");
            return;
        }

        // STEP 10: Save exchange transaction

        boolean success = transactionDao.processExchange(
                customerId,
                staff.user_id(),
                oldCylinderId,
                newCylinder.cylinder_id(),
                returnedCondition
        );

        if (success) {

            System.out.println("\nCylinder exchange completed successfully!");

            System.out.printf(
                    "Amount paid: ₱%.2f%n",
                    finalAmount
            );

        } else {

            System.out.println("\nExchange failed. No changes were saved.");
        }
    }



    private void exchangeExternalCylinder(User staff) {

        CustomerDao customerDao = new CustomerDao();

        System.out.println("\n========== EXTERNAL CYLINDER EXCHANGE ==========");

        // STEP 1: Display registered customers

        List<Customer> customers = customerDao.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers registered.");
            return;
        }

        System.out.println("\nREGISTERED CUSTOMERS");

        for (Customer customer : customers) {
            System.out.printf(
                    "ID: %d | Name: %s%n",
                    customer.customer_id(),
                    customer.name()
            );
        }

        // STEP 2: Select customer

        System.out.print("\nEnter Customer ID: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid customer ID.");
            scanner.nextLine();
            return;
        }

        int customerId = scanner.nextInt();
        scanner.nextLine();

        Customer customer = customerDao.getCustomerById(customerId);

        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        // STEP 3: Enter external brand

        System.out.print("\nEnter External Cylinder Brand: ");

        String externalBrand = scanner.nextLine().trim();

        if (externalBrand.isEmpty()) {
            System.out.println("Brand name cannot be empty.");
            return;
        }


// STEP 4: Display available replacement sizes

        String[] sizes = {"S1", "S2", "S3"};

        System.out.println("\nAVAILABLE REPLACEMENT SIZES");

        for (String size : sizes) {

            List<Cylinder> available =
                    cylinderDao.getAvailableCylindersBySize(size);

            double price = switch (size) {
                case "S1" -> 600.00;
                case "S2" -> 850.00;
                case "S3" -> 1700.00;
                default -> 0.00;
            };

            System.out.printf(
                    "%s | Price: ₱%.2f | Available: %d%n",
                    size,
                    price,
                    available.size()
            );
        }

// STEP 5: Select replacement size

        System.out.print("\nEnter replacement size (S1/S2/S3): ");

        String newSize = scanner.nextLine().trim().toUpperCase();

        if (!newSize.equals("S1") &&
                !newSize.equals("S2") &&
                !newSize.equals("S3")) {

            System.out.println("Invalid cylinder size.");
            return;
        }

// STEP 6: Retrieve available replacements

        List<Cylinder> replacements =
                cylinderDao.getAvailableCylindersBySize(newSize);

        if (replacements.isEmpty()) {
            System.out.println("No available cylinders for this size.");
            return;
        }

        Cylinder newCylinder = replacements.get(0);

// Display selected replacement

        System.out.println("\nSELECTED REPLACEMENT CYLINDER");

        System.out.println("Cylinder ID: " + newCylinder.cylinder_id());
        System.out.println("Size: " + newCylinder.size());
        System.out.printf("Price: ₱%.2f%n", newCylinder.price());


// STEP 7: Calculate external exchange payment

        double exchangeCredit = 100.00;
        double deposit = 300.00;

        double finalAmount =
                newCylinder.price() - exchangeCredit + deposit;

// STEP 8: Display exchange summary

        System.out.println("\n========== EXTERNAL EXCHANGE SUMMARY ==========");

        System.out.println("Customer: " + customer.name());
        System.out.println("External Brand: " + externalBrand);

        System.out.println("Replacement Cylinder ID: " + newCylinder.cylinder_id());
        System.out.println("Replacement Size: " + newCylinder.size());

        System.out.printf(
                "Replacement Price: ₱%.2f%n",
                newCylinder.price()
        );

        System.out.printf(
                "Exchange Credit: -₱%.2f%n",
                exchangeCredit
        );

        System.out.printf(
                "New Deposit: ₱%.2f%n",
                deposit
        );

        System.out.println("----------------------------------------------");

        System.out.printf(
                "TOTAL AMOUNT TO PAY: ₱%.2f%n",
                finalAmount
        );


// STEP 9: Confirm exchange

        System.out.print("\nConfirm external exchange? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Exchange cancelled.");
            return;
        }

        // STEP 10: Process external exchange

        boolean success = transactionDao.processExternalExchange(
                customerId,
                staff.user_id(),
                externalBrand,
                newCylinder.cylinder_id()
        );

        if (success) {

            System.out.printf(
                    "%nExternal exchange completed successfully!%n"
            );

            System.out.printf(
                    "Amount Paid: ₱%.2f%n",
                    finalAmount
            );

        } else {

            System.out.println(
                    "External exchange failed. Please try again."
            );
        }

    }


    private void exchangeCylinder(User staff) {

        System.out.println("\n========== EXCHANGE CYLINDER ==========");
        System.out.println("1. Business-Owned Cylinder (Internal)");
        System.out.println("2. External-Brand Cylinder");
        System.out.println("3. Back");

        System.out.print("\nSelect exchange type: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid choice.");
            scanner.nextLine();
            return;
        }

        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {

            case 1:
                exchangeBusinessCylinder(staff);
                break;

            case 2:
                exchangeExternalCylinder(staff);
                break;

            case 3:
                System.out.println("Returning to Staff Menu...");
                break;

            default:
                System.out.println("Invalid choice.");
        }
    }


    private void returnCylinder(User staff) {

        System.out.println("\n===== RETURN LPG CYLINDER =====");

        // STEP 1: Display customers with assigned cylinders
        List<Customer> customers = new ArrayList<>();

        for (Customer customer : customerDao.getAllCustomers()) {
            if (!cylinderDao.getCustomerCylinders(customer.customer_id()).isEmpty()) {
                customers.add(customer);
            }
        }

        if (customers.isEmpty()) {
            System.out.println("No registered customers found.");
            return;
        }

        System.out.printf("%-5s | %-20s | %-15s%n",
                "ID", "NAME", "CONTACT");

        System.out.println("---------------------------------------------");

        for (Customer customer : customers) {
            System.out.printf("%-5d | %-20s | %-15s%n",
                    customer.customer_id(),
                    customer.name(),
                    customer.contact());
        }

        // STEP 2: Select customer
        System.out.print("\nEnter Customer ID: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid customer ID.");
            scanner.nextLine();
            return;
        }

        int customerId = scanner.nextInt();
        scanner.nextLine();

        Customer selectedCustomer = customerDao.getCustomerById(customerId);

        if (selectedCustomer == null) {
            System.out.println("Customer not found.");
            return;
        }

        List<Cylinder> cylinders =
                cylinderDao.getCustomerCylinders(customerId);

        if (cylinders.isEmpty()) {
            System.out.println("This customer has no assigned cylinders to return.");
            return;
        }

        // STEP 3: Display customer's cylinders
        System.out.println("\n===== CUSTOMER'S CYLINDERS =====");

        System.out.printf("%-12s | %-10s | %-15s | %-12s%n",
                "CYLINDER ID", "SIZE", "CONDITION", "DEPOSIT");

        System.out.println("------------------------------------------------------");

        for (Cylinder cylinder : cylinders) {
            System.out.printf("%-12d | %-10s | %-15s | ₱%-11.2f%n",
                    cylinder.cylinder_id(),
                    cylinder.size(),
                    cylinder.condition(),
                    cylinder.deposit_paid());
        }

        // STEP 4: Select cylinder
        System.out.print("\nEnter Cylinder ID to return: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid cylinder ID.");
            scanner.nextLine();
            return;
        }

        int cylinderId = scanner.nextInt();
        scanner.nextLine();

        boolean found = false;

        for (Cylinder cylinder : cylinders) {
            if (cylinder.cylinder_id() == cylinderId) {
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Invalid Cylinder ID. Please select from the list.");
            return;
        }

        // STEP 5: Check returned cylinder condition
        System.out.println("\n========== CYLINDER CONDITION ==========");
        System.out.println("1. GOOD");
        System.out.println("2. NEEDS MAINTENANCE");

        System.out.print("Select returned cylinder condition: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid selection.");
            scanner.nextLine();
            return;
        }

        int conditionChoice = scanner.nextInt();
        scanner.nextLine();

        String returnedCondition;

        if (conditionChoice == 1) {
            returnedCondition = "GOOD";
        } else if (conditionChoice == 2) {
            returnedCondition = "NEEDS MAINTENANCE";
        } else {
            System.out.println("Invalid condition selection.");
            return;
        }

        // STEP 6: Confirm return
        System.out.println("\n========== RETURN SUMMARY ==========");
        System.out.println("Customer: " + selectedCustomer.name());
        System.out.println("Cylinder ID: " + cylinderId);
        System.out.println("Returned Condition: " + returnedCondition);

        System.out.print("\nAre you sure you want to return this cylinder? (Y/N): ");

        String confirm = scanner.nextLine().trim();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Cylinder return cancelled.");
            return;
        }

        // STEP 7: Save return transaction
        boolean success = transactionDao.processReturn(
                customerId,
                staff.user_id(),
                cylinderId,
                returnedCondition
        );


        if (success) {
            System.out.println("\nCylinder returned successfully!");

            if (returnedCondition.equals("GOOD")) {
                System.out.println("Cylinder status: FOR REFILLING");
            } else {
                System.out.println("Cylinder status: MAINTENANCE");
            }

        } else {
            System.out.println("\nFailed to process cylinder return.");
        }
    }


    private void updateCustomerInformation(User staff) {

        System.out.println("\n========== UPDATE CUSTOMER INFORMATION ==========");

        List<Customer> customers = customerDao.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No registered customers found.");
            return;
        }

        // Display customers
        System.out.println("\n==================== ALL REGISTERED CUSTOMERS ====================");

        System.out.println("+------+----------------------+---------------+--------------------------------+");

        System.out.printf("| %-4s | %-20s | %-13s | %-30s |%n",
                "ID", "Name", "Contact", "Address");

        System.out.println("+------+----------------------+---------------+--------------------------------+");

        for (Customer customer : customers) {

            System.out.printf("| %-4d | %-20.20s | %-13s | %-30.30s |%n",
                    customer.customer_id(),
                    customer.name(),
                    customer.contact(),
                    customer.address());
        }

        System.out.println("+------+----------------------+---------------+--------------------------------+");

        // Select customer
        int customerId;

        while (true) {

            System.out.print("\nEnter Customer ID (0 to cancel): ");
            String input = scanner.nextLine().trim();

            try {
                customerId = Integer.parseInt(input);

                if (customerId == 0) {
                    System.out.println("Operation cancelled.");
                    return;
                }

                if (customerId < 0) {
                    System.out.println("Customer ID must be a positive number.");
                    continue;
                }

                break;

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }

        // Find selected customer
        Customer selectedCustomer = null;

        for (Customer customer : customers) {
            if (customer.customer_id() == customerId) {
                selectedCustomer = customer;
                break;
            }
        }

        if (selectedCustomer == null) {
            System.out.println("Customer ID not found.");
            return;
        }

        // Display selected customer
        System.out.println("\n========== SELECTED CUSTOMER ==========");
        System.out.println("Customer ID: " + selectedCustomer.customer_id());
        System.out.println("Name: " + selectedCustomer.name());
        System.out.println("Contact: " + selectedCustomer.contact());
        System.out.println("Address: " + selectedCustomer.address());

        // Select information to update
        System.out.println("\n========== SELECT INFORMATION ==========");
        System.out.println("[1] Update Customer Name");
        System.out.println("[2] Update Contact Number");
        System.out.println("[3] Update Address");
        System.out.println("[4] Back");

        System.out.print("Enter choice: ");
        String choice = scanner.nextLine().trim();

        String field;
        String newValue;

        switch (choice) {

            case "1":
                field = "name";
                System.out.print("Enter New Customer Name: ");
                newValue = scanner.nextLine().trim();
                break;

            case "2":
                field = "contact";
                System.out.print("Enter New Contact Number: ");
                newValue = scanner.nextLine().trim();
                break;

            case "3":
                field = "address";
                System.out.print("Enter New Address: ");
                newValue = scanner.nextLine().trim();
                break;

            case "4":
                return;

            default:
                System.out.println("Invalid choice!");
                return;
        }

        // Confirm update
        while (true) {

            System.out.print("\nConfirm changes? (Y/N): ");
            String confirm = scanner.nextLine().trim();

            if (confirm.equalsIgnoreCase("N")) {
                System.out.println("Update cancelled.");
                return;
            }

            if (confirm.equalsIgnoreCase("Y")) {
                break;
            }

            System.out.println("Invalid input! Please enter Y or N.");
        }

        // Update customer information
        if (customerDao.updateCustomerInformation(
                customerId, field, newValue)) {

            activityLogDao.logAction(
                    staff.user_id(),
                    "CUSTOMER_UPDATE",
                    "Staff " + staff.user_id()
                            + " updated " + field
                            + " of customer ID " + customerId + "."
            );
        }
    }


}
