# United Quiz: Backend

The API for the Manchester United quiz. It picks the questions, checks the answers, keeps the score and runs the leaderboard.

The site is in [United-FE](https://github.com/alakijaayo/United-FE).

## Built with

Java 17, Spring Boot 4 and Maven. It runs on AWS Lambda with DynamoDB.

## Run it locally

You need Java 17 or newer, and Maven.

```bash
mvn spring-boot:run
```

It starts on http://localhost:8080. Games and scores are kept in memory, so you don't need AWS, but they're lost when it stops.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| POST | `/start` | Starts a game and returns its `gameId` |
| GET | `/{level}/{gameId}` | Current question, or the next one if it's been answered |
| POST | `/checkAnswer/{gameId}` | Checks an answer: `{"userChoice": "1999"}` |
| GET | `/game/{gameId}` | Score, question count and level so far |
| POST | `/score/{gameId}` | Saves a finished game: `{"name": "Ayo"}`. Returns the player's place |
| GET | `/leaderboard/{level}` | Top 20 for a level |

`level` is `easy`, `medium` or `hard`.

| Error | Meaning |
|---|---|
| 400 | The answer isn't valid JSON, or the name isn't 1 to 20 characters |
| 404 | Game not found |
| 409 | Doesn't fit the game: wrong level, already answered, not finished or already saved |

## Storage

| Profile | Used | Games and scores |
|---|---|---|
| default | Locally | In memory |
| `lambda` | On AWS | DynamoDB: `united-quiz-games` and `united-quiz-scores` |

Unfinished and finished games expire after 24 hours without use. Scores are kept.

The best score comes first, and ties go to whoever finished first.

## Adding questions

Questions are in `src/main/resources/data`, one file per level. Add new ones to the end of the list:

- `number` must be the question's position in the list, because answers are looked up by it.
- `correct` must match one of the four options exactly.

## Deployment

Pushing to `main` runs `buildspec.yml` in AWS CodeBuild. It builds the app, publishes a new version of the `united-quiz` Lambda and points the `live` alias at it.

To roll back, point `live` at the previous version.
