package org.conclave;

import java.util.Collections;
import java.util.HashMap;
import java.util.Optional;

public class VoteBox {
  private HashMap<Cardinal, Integer> votes = new HashMap<>();
  private int totalVotes = 0;

  public void addVote(Cardinal cardinal) {
    totalVotes++;
    votes.put(cardinal, votes.getOrDefault(cardinal, 0) + 1);
  }

  /**
   * Counts the total number of votes cast in the vote box.
   *
   * @return the total number of votes, currently collected
   */
  public int countVotes() {
    return totalVotes;
  }

  /**
   * Returns the number of votes for a specific cardinal.
   *
   * @param cardinal the cardinal for which to get the vote count
   * @return the number of votes for the cardinal, or 0 if no votes have been cast for them
   */
  public int getVoteCount(Cardinal cardinal) {
    return votes.getOrDefault(cardinal, 0);
  }

  public Optional<Cardinal> getWinner() {
    if (votes.isEmpty()) {
      return Optional.empty();
    }
    var topVotedCardinal = getTopVotedCardinal();

    if (getVoteCount(topVotedCardinal) < countVotes() * 0.8) {
      return Optional.empty();
    }

    return Optional.of(getTopVotedCardinal());
  }

  public Cardinal getTopVotedCardinal() {
    return Collections.max(
            votes.entrySet(), (entry1, entry2) -> entry1.getValue().compareTo(entry2.getValue()))
        .getKey();
  }

  public void burnAllVotes() {
    totalVotes = 0; // Reset the total votes count
    votes.clear();
  }
}
