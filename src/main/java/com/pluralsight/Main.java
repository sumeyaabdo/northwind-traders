package com.pluralsight;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.apache.commons.dbcp2.BasicDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try (BasicDataSource dataSource = new BasicDataSource()) {
            dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
            dataSource.setUsername(System.getenv("DB_USERNAME"));
            dataSource.setPassword(System.getenv("DB_PASSWORD"));

            String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock FROM Products";

            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet results = statement.executeQuery()) {

                while (results.next()) {
                    System.out.printf("Product ID: %d%n", results.getInt("ProductID"));
                    System.out.printf("Name:       %s%n", results.getString("ProductName"));
                    System.out.printf("Price:      %.2f%n", results.getBigDecimal("UnitPrice"));
                    System.out.printf("Stock:      %d%n", results.getInt("UnitsInStock"));
                    System.out.println("------------------");
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
