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

    List<CandidateVoteCount> countValidVotesByCandidate() {
        DBConnection dbConnection = new DBConnection();
        List<CandidateVoteCount> candidateVoteCounts = new ArrayList<>();
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("""
                     select count(case when vote_type = 'VALID' THEN 1 end) as valid_vote_count, c.name as candidate_name
                     from vote
                              join public.candidate c on c.id = vote.candidate_id
                     group by c.name
                     """);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                CandidateVoteCount candidateVoteCount = new CandidateVoteCount();
                candidateVoteCount.setValidVoteCount(resultSet.getLong("valid_vote_count"));
                candidateVoteCount.setCandidateName(resultSet.getString("candidate_name"));
                candidateVoteCounts.add(candidateVoteCount);
            }
            return candidateVoteCounts;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    VoteSummary computeVoteSummary() {
        DBConnection dbConnection = new DBConnection();
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     """
                                  select count(case when vote_type = 'VALID' THEN 1 end) as valid_count,
                                                                                                        count(case when vote_type = 'BLANK' THEN 1 end) as blank_count,
                                                                                                        count(case when vote_type = 'NULL' THEN 1 end) as null_count
                                                                                                 from vote
                             """);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                VoteSummary voteSummary = new VoteSummary();
                voteSummary.setValidCount(resultSet.getLong("valid_count"));
                voteSummary.setBlankCount(resultSet.getLong("blank_count"));
                voteSummary.setNullCount(resultSet.getLong("null_count"));
                return voteSummary;
            }
            throw new RuntimeException("Unable to compute vote summary");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    double computeTurnoutRate() {
        DBConnection dbConnection = new DBConnection();
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     """
                                  select (total_votes::numeric / total_voters::numeric) * 100.0 as turn_out_rate
                                  from (select count(vote.id) as total_votes
                                        from vote) total_vote,
                                       (select count(id) as total_voters
                                        from voter) total_voter;
                             """);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getDouble("turn_out_rate");
            }
            throw new RuntimeException("Unable to compute vote summary");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    ElectionWinner findWinner() {
        DBConnection dbConnection = new DBConnection();
        try (Connection connection = dbConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     """
                                  select candidate_name, valid_vote_count
                                  from  valid_vote
                                  order by valid_vote_count desc
                                  limit 1;
                             """);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                ElectionWinner electionWinner = new ElectionWinner();
                electionWinner.setValidVoteCount(resultSet.getLong("valid_vote_count"));
                electionWinner.setCandidateName(resultSet.getString("candidate_name"));
                return electionWinner;
            }
            throw new RuntimeException("Unable to compute election winner");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
