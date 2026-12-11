package org.conclave;

import java.util.HashMap;
import java.util.logging.Logger;

public class Cardinal implements Speaker, Runnable {
  private static final Logger logger = Logger.getLogger(Cardinal.class.getName());

  private final String name;

  private final CardinalManager cardinalManager;

  private String speech;
  private boolean isSpeechValid = false;
  private final HashMap<Cardinal, String> speechMap = new HashMap<>();

  private Thread selfThread;
  private Decider decider;

  public Cardinal(String name, CardinalManager cardinalManager, Decider decider) {
    this.name = name;
    this.cardinalManager = cardinalManager;
    this.decider = decider;
  }

  public void start() {
    selfThread = new Thread(this, name);
    selfThread.setDaemon(true); // Set as a daemon thread to not block JVM exit
    selfThread.start();
  }

  @Override
  public String toString() {
    return this.name;
  }

  @Override
  public void run() {
    while (cardinalManager.isVoting()) {
      synchronized (cardinalManager) {
        // Wait for the voting round to start
        try {
          // Reset Variables
          speech = ""; // Reset speech
          isSpeechValid = false; // Reset speech validity
          speechMap.clear(); // Clear the speech map for the new round

          cardinalManager.setCardinalReady(this);

          cardinalManager.wait();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt(); // Restore interrupted status
          return; // Exit if interrupted
        }
      }

      // "Think" of some speech to give
      generateSpeech();

      // "Ask" for each cardinal's speech
      for (Cardinal cardinal : cardinalManager.getCardinals()) {
        if (cardinal == this) {
          continue; // Skip self to avoid voting for oneself
        }

        synchronized (cardinal) {
          // If the speech has not been generated yet, wait for it
          if (!cardinal.isSpeechValid) {
            try {
              cardinal.wait(); // Wait for the speech to be generated
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt(); // Restore interrupted status
              return; // Exit if interrupted
            }
          }
          speechMap.put(cardinal, cardinal.speech);
        }
      }

      cardinalManager
          .getLastBestVotedCardinal()
          .ifPresentOrElse(
              lastBestCardinal ->
                  cardinalManager.voteFor(
                      decider.voteFor(
                          this, speechMap, cardinalManager.getCardinals(), lastBestCardinal)),
              () ->
                  cardinalManager.voteFor(
                      decider.voteFor(this, speechMap, cardinalManager.getCardinals())));
    }
  }

  public String getName() {
    return name;
  }

  public String getSpeech() {
    return speech;
  }

  public void generateSpeech() {
    synchronized (this) {
      speech = AIRequester.getSpeechFor(this);
      isSpeechValid = true; // Mark the speech as valid
      logger.info(() -> "Cardinal %s generated speech: %s".formatted(name, speech));
      this.notifyAll(); // Notify any waiting cardinals that the speech is ready
      // kinda like "giving" the speech to the cardinals :)
    }
  }
}
