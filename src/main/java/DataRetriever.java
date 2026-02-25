import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DataRetriever {
    long countAllVotes() {
        DBConnection dbConnection = new DBConnection();
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("select count(id) as total_votes from vote");
             ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getLong("total_votes");
            }
            throw new RuntimeException("Unable to compute total votes");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
