import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBase {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/FinishWork"; // Замените на свои данные
        String user = "Gektor"; // Ваш логин
        String password = "Gektor"; // Ваш пароль

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            if (connection != null) {
                System.out.println("Соединение с базой данных успешно установлено!");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при подключении к базе данных: " + e.getMessage());
        }
    }
}