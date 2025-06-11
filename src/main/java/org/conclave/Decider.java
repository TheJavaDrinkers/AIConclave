package org.conclave;

import java.util.List;
import java.util.Map;

public interface Decider {
  /**
   * AI-based decision-making logic for voting in the conclave. This method processes the speeches
   * of the cardinals and decides which cardinal to vote for based on the speeches.
   *
   * <p>This interface is added so that mocks can be used for testing and demonstration purposes.
   *
   * @param cardinal
   * @param speeches
   * @param cardinals
   * @return
   */
  Cardinal voteFor(Cardinal cardinal, Map<Cardinal, String> speeches, List<Cardinal> cardinals);

  Cardinal voteFor(
      Cardinal cardinal,
      Map<Cardinal, String> speeches,
      List<Cardinal> cardinals,
      Cardinal lastBestVotedCardinal);
}
