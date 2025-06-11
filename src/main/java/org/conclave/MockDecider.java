package org.conclave;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class MockDecider implements Decider {
  public static final Random RANDOM = new Random();
  public static final int randomIndex = RANDOM.nextInt(133); // one of the 133 cardinals

  @Override
  public Cardinal voteFor(
      Cardinal cardinal,
      java.util.Map<Cardinal, String> speeches,
      java.util.List<Cardinal> cardinals) {
    // Mock logic to decide which cardinal to vote for based on speeches
    // For simplicity, let's just return the first cardinal in the list
    if (cardinals.isEmpty()) {
      return null; // No cardinals to vote for
    }

    return cardinals.get(0); // Return the first cardinal as a mock decision
  }

  public Cardinal voteFor(
      Cardinal cardinal,
      Map<Cardinal, String> speeches,
      List<Cardinal> cardinals,
      Cardinal lastBestVotedCardinal) {
    return lastBestVotedCardinal; // Mock logic to return the last best voted cardinal
  }
}
