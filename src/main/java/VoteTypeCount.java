import java.util.Objects;

public class VoteTypeCount {
    private VoteType voteType;
    private long count;

    public VoteType getVoteType() {
        return voteType;
    }

    public void setVoteType(VoteType voteType) {
        this.voteType = voteType;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "VoteTypeCount{" +
                "voteType=" + voteType +
                ", count=" + count +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof VoteTypeCount that)) return false;
        return count == that.count && voteType == that.voteType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(voteType, count);
    }
}
