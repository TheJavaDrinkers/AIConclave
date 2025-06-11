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

  /**
   * AI-based decision-making logic for voting in the conclave. This method processes the speeches
   * of the cardinals and decides which cardinal to vote for based on the speeches and the last best
   * voted cardinal.
   *
   * <p>This method is an overloaded version of the previous voteFor method, which also takes
   * lastBestVotedCardinal as an additional parameter to refine the voting decision. * @param
   * cardinal The cardinal who is voting. * @param speeches A map containing the speeches of all
   * cardinals. * @param cardinals A list of all cardinals participating in the vote. * @param
   * lastBestVotedCardinal The last best voted cardinal, which can influence the voting decision.
   */
  public Cardinal voteFor(
      Cardinal cardinal,
      java.util.Map<Cardinal, String> speeches,
      List<Cardinal> cardinals,
      Cardinal lastBestVotedCardinal) {
    // AI logic to decide which cardinal to vote for based on speeches and last best voted cardinal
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
