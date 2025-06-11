package org.conclave;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public class CardinalManager {
  private VoteBox voteBox = new VoteBox();

  public final List<Cardinal> cardinals;
  private boolean isVoteOngoing = true;

  private boolean hasJustReset = false; // Flag to indicate if the vote box has just been reset

  private ReentrantLock lock = new ReentrantLock();

  private final Object callBackLock = new Object(); // Lock for callback synchronization

  public CardinalManager(List<String> names, Decider decider) {
    cardinals = names.stream().map(name -> new Cardinal(name, this, decider)).toList();
  }

  public void startVoting() {
    lock.lock();
    try {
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
    } finally {
      lock.unlock();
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
    lock.lock();
    try {
      hasJustReset = false; // Reset the flag since a vote has been cast
      voteBox.addVote(cardinal);
      System.out.println("New vote for " + cardinal + "! Total Votes: " + voteBox.countVotes());
      if (voteBox.countVotes() >= cardinals.size()) {
        // All votes are in, process the results
        synchronized (callBackLock) {
          callBackLock.notifyAll(); // Notify the main thread to process the votes
        }
      }
    } finally {
      lock.unlock();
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

    try {
      // Wait a bit for the user to read that there is no winner
      // and also for the cardinals to prepare for the next round
      // since some may not have gotten back to the while loop yet

      Thread.sleep(750); // Wait for a while before continuing
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt(); // Restore interrupted status
    }
    hasJustReset = true; // Indicate that the vote box has just been reset

    synchronized (this) {
      this.notifyAll(); // Notify all cardinals to continue voting
    }
  }

  public boolean isVoting() {
    return isVoteOngoing;
  }

  public boolean hasJustReset() {
    return hasJustReset;
  }

  public int getTotalVotes() {
    return voteBox.countVotes();
  }

  public void runMainLoop() {
    while (isVoting()) {
      synchronized (callBackLock) {
        try {
          callBackLock.wait(); // Wait for a vote to be cast
          lock.lock(); // Lock to ensure thread safety while processing votes
          try {
            processVotes(); // Process the votes after a vote is cast
          } finally {
            lock.unlock(); // Unlock after processing votes
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt(); // Restore interrupted status
          return; // Exit if interrupted
        }
      }
    }
  }
}
