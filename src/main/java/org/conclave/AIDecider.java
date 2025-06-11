package org.conclave;

import java.util.List;

public class AIDecider implements Decider {
  /**
   * AI-based decision-making logic for voting in the conclave. This method processes the speeches
   * of the cardinals and decides which cardinal to vote for based on the speeches. * @param
   * cardinal The cardinal who is voting. * @param speeches A map containing the speeches of all
   * cardinals. * @param cardinals A list of all cardinals participating in the vote. * @return The
   * cardinal that the voting cardinal decides to vote for.
   */
  @Override
  public Cardinal voteFor(
      Cardinal cardinal, java.util.Map<Cardinal, String> speeches, List<Cardinal> cardinals) {
    // AI logic to decide which cardinal to vote for based on speeches
    // For simplicity, let's just return the first cardinal's speech
    // Process the speeches
    String votedCardinalName = AIRequester.voteFor(cardinal, speeches);
    return cardinals.stream()
        .parallel()
        .min(
            (c1, c2) ->
                Integer.compare(
                    StringUtils.levenshteinDistance(c1.getName(), votedCardinalName),
                    StringUtils.levenshteinDistance(c2.getName(), votedCardinalName)))
        .orElseThrow();
  }
}
