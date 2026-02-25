import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

    List<VoteTypeCount> countVotesByType() {
        DBConnection dbConnection = new DBConnection();
        List<VoteTypeCount> voteTypeCounts = new ArrayList<>();
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("""
                     select count(id) as vote_count, vote_type
                     from vote
                     group by vote_type;
                     """);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                VoteTypeCount voteTypeCount = new VoteTypeCount();
                voteTypeCount.setCount(resultSet.getLong("vote_count"));
                voteTypeCount.setVoteType(VoteType.valueOf(resultSet.getString("vote_type")));
                voteTypeCounts.add(voteTypeCount);
            }
            return voteTypeCounts;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
