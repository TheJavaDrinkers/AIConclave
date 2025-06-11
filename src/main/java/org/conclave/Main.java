package org.conclave;

import java.util.List;

public class Main {
  public static void main(String[] args) {
    CardinalManager cardinalManager =
        new CardinalManager(List.of(Constants.CardinalDetails.kNames));

    cardinalManager.startVoting();

    // Wait for the voting to finish
    while (cardinalManager.isVoting()) {
      try {
        Thread.sleep(1000); // Sleep to avoid busy waiting
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt(); // Restore interrupted status
        break; // Exit if interrupted
      }
    }
  }
}
