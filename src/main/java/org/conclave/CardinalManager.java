package org.conclave;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public class CardinalManager {
  private final VoteBox voteBox = new VoteBox();

  public final List<Cardinal> cardinals;
  private boolean isVoteOngoing = true;

  private final ReentrantLock lock = new ReentrantLock();

  private final Object callBackLock = new Object(); // Lock for callback synchronization

  private Cardinal lastBestVotedCardinal; // Placeholder for the last best voted cardinal
  private int cardinalsCompleted;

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

      while (!getCardinalsReady()) {
        try {
          Thread.sleep(1000); // Give some time for cardinals to startup
          System.out.println("Total Cardinals Ready: " + cardinalsCompleted);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt(); // Restore interrupted status
        }
      }

      synchronized (this) {
        this.notifyAll(); // Notify all cardinals to start voting
      }
    } finally {
      lock.unlock();
    }
  }

  synchronized public void setCardinalReady(Cardinal cardinal) {
    cardinalsCompleted++;
  }

  synchronized private boolean getCardinalsReady() {
    return cardinalsCompleted == cardinals.size();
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
   * @param cardinal The cardinal to vote for (NOT YOURSELF)
   */
  public void voteFor(Cardinal cardinal) {
    lock.lock();
    try {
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

  /**
   * Processes the votes and determines the winner.
   *
   * <p>This method is called by the main loop to process the votes after a vote is cast.
   */
  private void processVotes() {
    // Process the votes and determine the pope
    Optional<Cardinal> pope = voteBox.getWinner();
    if (pope.isPresent()) {
      // WHITE SMOKE, announce the pope
      System.out.printf(
          "%n%nWHITE SMOKE!!! %nThe NEW POPE is: %s With %d votes!%n",
          pope.get().getName(), voteBox.getVoteCount(pope.get()));
      isVoteOngoing = false; // End the voting process
      return;
    }

    // BLACK SMOKE, no pope, continue voting
    Cardinal nearlyWinningCardinal = voteBox.getTopVotedCardinal();
    lastBestVotedCardinal = nearlyWinningCardinal; // Update the last best voted cardinal
    System.out.printf(
        "%n%nBLACK SMOKE! No POPE this round.%n%s is leading with %d votes!%n",
        nearlyWinningCardinal.getName(), voteBox.getVoteCount(nearlyWinningCardinal));

    voteBox.burnAllVotes();

    try {
      // Wait a bit for the user to read that there is no pope
      // and also for the cardinals to prepare for the next round
      // since some may not have gotten back to the while loop yet

      Thread.sleep(750); // Wait for a while before continuing
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt(); // Restore interrupted status
    }

    synchronized (this) {
      this.notifyAll(); // Notify all cardinals to continue voting
    }
  }

  public boolean isVoting() {
    return isVoteOngoing;
  }

  public Optional<Cardinal> getLastBestVotedCardinal() {
    return Optional.ofNullable(lastBestVotedCardinal);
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
