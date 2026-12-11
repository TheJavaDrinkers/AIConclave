package org.conclave;

import java.util.List;

public class Main {
  public static void main(String[] args) {
    // Best Explanation of this codebase: https://www.youtube.com/watch?v=-P-ein58laA

    // Pick how you wish to decide the voting logic, most preferably use the AI decider but be
    // prepared to wait hours

    Decider decider = new AIDecider(); // Use for actually business voting logic
    // Decider decider = new MockDecider(); // Use for testing
    // Decider decider = new RealisticMockDecider(); // Use for Gaussian distribution voting

    // I legit ran out of money...
    CardinalManager cardinalManager =
        new CardinalManager(List.of(Constants.CardinalDetails.kNames).subList(0, 130), decider);

    cardinalManager.startVoting();

    cardinalManager.runMainLoop();
  }
}
