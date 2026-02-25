import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        DBConnection dbConnection = new DBConnection();
        try (Connection conn = dbConnection.getConnection()) {
            System.out.println("Connected to the database : " + conn);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
