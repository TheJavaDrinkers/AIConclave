# AIConclave

A multithreaded Java simulation of a papal conclave. Every cardinal is an AI.

Each cardinal runs on its own thread. In every voting round, each cardinal uses
OpenAI's API to write a short campaign speech, reads the speeches of every other
cardinal, and then casts a vote. When one cardinal gets at least 80% of the votes,
the program prints WHITE SMOKE and the name of the new pope. Otherwise it prints
BLACK SMOKE and the leading candidate, clears the ballots, and starts another round.
In every later round, each cardinal passes the previous round's leader to its `Decider`.

## How it works

| Class | Role |
| --- | --- |
| `Main` | Picks a `Decider` and starts the conclave with 130 cardinals. |
| `CardinalManager` | Starts the cardinal threads, collects votes, and runs each round. |
| `Cardinal` | One thread per cardinal. It writes a speech, waits for the other speeches, then votes. |
| `VoteBox` | Thread-safe vote counter that decides whether there is a winner. |
| `AIRequester` | Sends requests to the OpenAI API (GPT-4.1 mini, GPT-4.1 nano, GPT-4o mini) and retries after rate limits. |
| `Decider` | Interface for the voting logic. The three implementations are listed below. |
| `StringUtils` | Levenshtein distance, used to match the AI's answer to a real cardinal's name. |
| `Constants` | The prompts and the list of cardinal names. |

### Deciders

Choose one in `Main.java`:

- `AIDecider` sends each vote to OpenAI as a separate request, so a run is slow and costs money.
- `MockDecider` makes every cardinal vote for the same cardinal. Use it to test the threading without vote requests.
- `RealisticMockDecider` draws votes from a Gaussian distribution centered on the middle of the list.

Speeches always come from OpenAI, whichever decider you pick.

## Running it

Requirements:

- JDK 17 or newer
- An OpenAI API key in the `OPENAI_API_KEY` environment variable

```bash
export OPENAI_API_KEY=sk-...
./gradlew build
```

Then run `org.conclave.Main` from your IDE. The Gradle build has no `run` task.

To format the code:

```bash
./gradlew spotlessApply
```

With `AIDecider` and 130 cardinals, each round sends at least 260 API requests:
130 speeches and 130 votes. Rate-limit retries add more. Watch your usage and costs.
