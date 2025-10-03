package com.example;

import java.sql.*;
import java.util.Properties;

public class App {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/FinishWork";
    private static final String USER = "Gektor";
    private static final String PASSWORD = "Gektor";

    public static void main(String[] args) {
        Connection conn = null;
        try {
            // 1. Подключение к базе данных
            conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            conn.setAutoCommit(false);  // Отключаем авто-коммит для работы с транзакциями

            // 2. Демонстрация CRUD операций

            // Вставка нового товара и покупателя
            createOrder(conn);  // Замените на вызов createOrder

            // Создание заказа для покупателя
            // createOrder(conn); // Этот вызов можно удалить, так как уже вызывается выше

            // Чтение последних 5 заказов с JOIN
            fetchLastFiveOrders(conn);

            // Обновление товара
            updateProduct(conn);

            // Удаление тестовых данных
            deleteTestData(conn);

            // Завершаем транзакцию
            conn.commit();
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();  // Откатить транзакцию в случае ошибки
                    System.err.println("Произошла ошибка, изменения отменены.");
                }
            } catch (SQLException ex) {
                System.err.println("Не удалось откатить транзакцию: " + ex.getMessage());
            }
            System.err.println("Ошибка работы с базой данных: " + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Ошибка при закрытии соединения: " + e.getMessage());
            }
        }
    }

    // 2.1 Вставка товара и покупателя
    private static void createOrder(Connection conn) throws SQLException {
        // Вставляем статус, если он ещё не существует
        String insertStatusSQL = "INSERT INTO order_status (status_name) SELECT ? WHERE NOT EXISTS (SELECT 1 FROM order_status WHERE status_name = ?)";
        try (PreparedStatement stmtStatus = conn.prepareStatement(insertStatusSQL)) {
            stmtStatus.setString(1, "New");
            stmtStatus.setString(2, "New");
            stmtStatus.executeUpdate();
            System.out.println("Статус 'New' добавлен (если не существовал).");
        }

        // Вставляем товар в таблицу product
        String insertProductSQL = "INSERT INTO product (description, price, quantity, category) VALUES (?, ?, ?, ?)";
        int productId = -1;

        try (PreparedStatement stmtProduct = conn.prepareStatement(insertProductSQL, Statement.RETURN_GENERATED_KEYS)) {
            stmtProduct.setString(1, "Product1");
            stmtProduct.setDouble(2, 100.0);
            stmtProduct.setInt(3, 50);
            stmtProduct.setString(4, "Category1");
            stmtProduct.executeUpdate();

            try (ResultSet generatedKeys = stmtProduct.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    productId = generatedKeys.getInt(1);
                    System.out.println("Создан товар с ID: " + productId);
                }
            }
        }

        // Вставляем покупателя в таблицу customer
        String insertCustomerSQL = "INSERT INTO customer (first_name, last_name, phone, email) VALUES (?, ?, ?, ?)";
        int customerId = -1;

        try (PreparedStatement stmtCustomer = conn.prepareStatement(insertCustomerSQL, Statement.RETURN_GENERATED_KEYS)) {
            stmtCustomer.setString(1, "John");
            stmtCustomer.setString(2, "Doe");
            stmtCustomer.setString(3, "+1234567890");
            stmtCustomer.setString(4, "john.doe@example.com");
            stmtCustomer.executeUpdate();

            try (ResultSet generatedKeys = stmtCustomer.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    customerId = generatedKeys.getInt(1);
                    System.out.println("Создан покупатель с ID: " + customerId);
                }
            }
        }

        // Создаём заказ с использованием productId и customerId
        String insertOrderSQL = "INSERT INTO orders (product_id, customer_id, quantity, status_id) VALUES (?, ?, ?, (SELECT id FROM order_status WHERE status_name = ? LIMIT 1))";
        try (PreparedStatement stmtOrder = conn.prepareStatement(insertOrderSQL)) {
            stmtOrder.setInt(1, productId);  // Используем ID товара
            stmtOrder.setInt(2, customerId); // Используем ID покупателя
            stmtOrder.setInt(3, 5);          // Количество
            stmtOrder.setString(4, "New");   // Статус заказа
            stmtOrder.executeUpdate();
            System.out.println("Заказ для покупателя с ID " + customerId + " создан.");
        }
    }
    // 2.3 Чтение последних 5 заказов с JOIN
    private static void fetchLastFiveOrders(Connection conn) throws SQLException {
        String querySQL = "SELECT o.id, o.quantity, p.description AS product_description, c.first_name || ' ' || c.last_name AS customer_name, s.status_name " +
                "FROM orders o " +
                "JOIN product p ON o.product_id = p.id " +
                "JOIN customer c ON o.customer_id = c.id " +
                "JOIN order_status s ON o.status_id = s.id " +
                "ORDER BY o.id DESC LIMIT 5";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(querySQL)) {

            while (rs.next()) {
                System.out.println("Order ID: " + rs.getInt("id") +
                        ", Product: " + rs.getString("product_description") +
                        ", Customer: " + rs.getString("customer_name") +
                        ", Status: " + rs.getString("status_name") +
                        ", Quantity: " + rs.getInt("quantity"));
            }
        }
    }

    // 2.4 Обновление товара
    private static void updateProduct(Connection conn) throws SQLException {
        String updateSQL = "UPDATE product SET price = ?, quantity = ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(updateSQL)) {
            stmt.setDouble(1, 120.0);  // Новая цена
            stmt.setInt(2, 45);         // Новое количество
            stmt.setInt(3, 1);          // ID товара
            stmt.executeUpdate();

            System.out.println("Цена и количество товара обновлены.");
        }
    }

    // 2.5 Удаление тестовых данных
    private static void deleteTestData(Connection conn) throws SQLException {
        String deleteProductSQL = "DELETE FROM product WHERE description = ?";
        String deleteCustomerSQL = "DELETE FROM customer WHERE email = ?";
        String deleteOrderSQL = "DELETE FROM orders WHERE customer_id = ?";

        try (PreparedStatement stmtProduct = conn.prepareStatement(deleteProductSQL);
             PreparedStatement stmtCustomer = conn.prepareStatement(deleteCustomerSQL);
             PreparedStatement stmtOrder = conn.prepareStatement(deleteOrderSQL)) {

            stmtProduct.setString(1, "Product1");
            stmtProduct.executeUpdate();

            stmtCustomer.setString(1, "john.doe@example.com");
            stmtCustomer.executeUpdate();

            stmtOrder.setInt(1, 1);  // customer_id
            stmtOrder.executeUpdate();

            System.out.println("Тестовые данные удалены.");
        }
    }
}