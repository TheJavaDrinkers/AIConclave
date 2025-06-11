package org.conclave;

import java.util.Random;

public class RealisticMockDecider implements Decider {
  public static final Random RANDOM = new Random();

  @Override
  public Cardinal voteFor(
      Cardinal cardinal,
      java.util.Map<Cardinal, String> speeches,
      java.util.List<Cardinal> cardinals) {
    // Realistic mock logic to decide which cardinal to vote for based on speeches
    // For simplicity, let's just return a random cardinal from the list
    if (cardinals.isEmpty()) {
      return null; // No cardinals to vote for
    }

    // Use a Gaussian distribution to simulate more realistic voting behavior
    // The mean is set to the middle of the list, and the standard deviation is 1
    // This will give a higher chance of selecting cardinals near the middle of the list

    int randomIndex = (int) (RANDOM.nextGaussian() + 1 * (cardinals.size() / 2.0));
    return cardinals.get(randomIndex); // Return a random cardinal as a mock decision
  }

  public Cardinal voteFor(
      Cardinal cardinal,
      java.util.Map<Cardinal, String> speeches,
      java.util.List<Cardinal> cardinals,
      Cardinal lastBestVotedCardinal) {
    // Realistic mock logic to return the last best voted cardinal
    // This simulates a more realistic voting behavior where cardinals may stick with their last
    // choice
    return lastBestVotedCardinal; // Return the last best voted cardinal
  }
}
