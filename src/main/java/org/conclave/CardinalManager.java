package org.conclave;

import java.util.List;
import java.util.Optional;

public class CardinalManager {
  private VoteBox voteBox = new VoteBox();

  private List<Cardinal> cardinals;
  private boolean isVoteOngoing = true;

  public CardinalManager(List<String> names) {
    cardinals = names.stream().map(name -> new Cardinal(name, this)).toList();
  }

  public void startVoting() {
    isVoteOngoing = true;
    voteBox.burnAllVotes(); // Reset the vote box for a new voting round
    for (Cardinal cardinal : cardinals) {
      cardinal.start(); // Start each cardinal's thread
    }

    try {
      Thread.sleep(1000); // Give some time for cardinals to startup
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt(); // Restore interrupted status
    }

    synchronized (this) {
      this.notifyAll(); // Notify all cardinals to start voting
    }
  }

  public void stopVote() {
    isVoteOngoing = false;
  }

  public List<Cardinal> getCardinals() {
    return cardinals;
  }

  /**
   * Votes for a cardinal. This method is called by each cardinal to cast their vote.
   *
   * <p>The main voting logic continues from here
   *
   * @param cardinal
   */
  public void voteFor(Cardinal cardinal) {
    voteBox.addVote(cardinal);
    System.out.println("New vote for " + cardinal + "! Total Votes: " + voteBox.countVotes());
    if (voteBox.countVotes() >= cardinals.size()) {
      // All votes are in, process the results
      processVotes();
    }
  }

  private void processVotes() {
    // Process the votes and determine the winner
    Optional<Cardinal> winner = voteBox.getWinner();
    if (winner.isPresent()) {
      // WHITE SMOKE, announce the winner
      System.out.println("The winner is: " + winner.get().getName());
      isVoteOngoing = false; // End the voting process
      return;
    }

    // BLACK SMOKE, no winner, continue voting
    System.out.println("No winner, continue voting.");
    voteBox.burnAllVotes();
    synchronized (this) {
      this.notifyAll(); // Notify all cardinals to continue voting
    }
  }

  public boolean isVoting() {
    return isVoteOngoing;
  }
}
