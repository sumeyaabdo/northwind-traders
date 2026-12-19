package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (BasicDataSource dataSource = new BasicDataSource();
             Scanner scanner = new Scanner(System.in)) {

            dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
            dataSource.setUsername(System.getenv("DB_USERNAME"));
            dataSource.setPassword(System.getenv("DB_PASSWORD"));

            while (true) {
                System.out.println("\nWhat do you want to do?");
                System.out.println("1) Display all products");
                System.out.println("2) Display all customers");
                System.out.println("3) Display all categories");
                System.out.println("0) Exit");
                System.out.print("Select an option: ");

                if (!scanner.hasNextLine()) {
                    return;
                }

                switch (scanner.nextLine().trim()) {
                    case "1" -> displayProducts(dataSource);
                    case "2" -> displayCustomers(dataSource);
                    case "3" -> displayCategoriesAndProducts(dataSource, scanner);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Please enter 1, 2, 3, or 0.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void displayProducts(BasicDataSource dataSource) throws SQLException {
        String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock FROM Products";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                printProduct(results);
            }
        }
    }

    private static void displayCustomers(BasicDataSource dataSource) throws SQLException {
        String sql = """
                SELECT ContactName, CompanyName, City, Country, Phone
                FROM Customers
                ORDER BY Country
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                System.out.printf("Contact Name: %s%n", results.getString("ContactName"));
                System.out.printf("Company Name: %s%n", results.getString("CompanyName"));
                System.out.printf("City:         %s%n", results.getString("City"));
                System.out.printf("Country:      %s%n", results.getString("Country"));
                System.out.printf("Phone:        %s%n", results.getString("Phone"));
                System.out.println("------------------");
            }
        }
    }

    private static void displayCategoriesAndProducts(
            BasicDataSource dataSource, Scanner scanner) throws SQLException {

        String sql = "SELECT CategoryID, CategoryName FROM Categories ORDER BY CategoryID";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                System.out.printf("%d) %s%n",
                        results.getInt("CategoryID"),
                        results.getString("CategoryName"));
            }
        }

        System.out.print("Enter a category ID: ");
        if (!scanner.hasNextLine()) {
            return;
        }

        int categoryId;
        try {
            categoryId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a whole-number category ID.");
            return;
        }

        displayProductsByCategory(dataSource, categoryId);
    }

    private static void displayProductsByCategory(
            BasicDataSource dataSource, int categoryId) throws SQLException {

        String sql = """
                SELECT ProductID, ProductName, UnitPrice, UnitsInStock
                FROM Products
                WHERE CategoryID = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Pass the category ID as a value in the prepared statement.
            statement.setInt(1, categoryId);

            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    System.out.println("No products found for that category ID.");
                    return;
                }

                do {
                    printProduct(results);
                } while (results.next());
            }
        }
    }

    private static void printProduct(ResultSet results) throws SQLException {
        System.out.printf("Product ID: %d%n", results.getInt("ProductID"));
        System.out.printf("Name:       %s%n", results.getString("ProductName"));
        System.out.printf("Price:      %.2f%n", results.getBigDecimal("UnitPrice"));
        System.out.printf("Stock:      %d%n", results.getInt("UnitsInStock"));
        System.out.println("------------------");
    }
}
