import java.util.Objects;

public class ElectionWinner {
    private  String candidateName;
    private Long validVoteCount;

    @Override
    public String toString() {
        return "ElectionWinner{" +
                "candidateName='" + candidateName + '\'' +
                ", validVoteCount=" + validVoteCount +
                '}';
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public Long getValidVoteCount() {
        return validVoteCount;
    }

    public void setValidVoteCount(Long validVoteCount) {
        this.validVoteCount = validVoteCount;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ElectionWinner that)) return false;
        return Objects.equals(candidateName, that.candidateName) && Objects.equals(validVoteCount, that.validVoteCount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(candidateName, validVoteCount);
    }
}
