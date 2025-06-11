package org.conclave;

import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class VoteBox {
  private ConcurrentHashMap<Cardinal, AtomicInteger> votes = new ConcurrentHashMap<>();
  private AtomicInteger totalVotes = new AtomicInteger(0);

  public void addVote(Cardinal cardinal) {
    totalVotes.incrementAndGet(); // Increment the total votes count
    votes.computeIfAbsent(cardinal, k -> new AtomicInteger(0)).incrementAndGet();
  }

  /**
   * Counts the total number of votes cast in the vote box.
   *
   * @return the total number of votes, currently collected
   */
  public int countVotes() {
    return totalVotes.get();
  }

  /**
   * Returns the number of votes for a specific cardinal.
   *
   * @param cardinal the cardinal for which to get the vote count
   * @return the number of votes for the cardinal, or 0 if no votes have been cast for them
   */
  public int getVoteCount(Cardinal cardinal) {
    return votes.getOrDefault(cardinal, new AtomicInteger(0)).get();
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
            votes.entrySet(),
            (entry1, entry2) -> Integer.compare(entry1.getValue().get(), entry2.getValue().get()))
        .getKey();
  }

  public void burnAllVotes() {
    totalVotes.set(0); // Reset the total votes count
    votes.clear();
  }
}
