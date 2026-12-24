package com.UnitedBE.Client;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class Leaderboard {
  private static final int ROWS = 20;
  private static final int MAX_NAME_LENGTH = 20;

  public record Row(String name, int score) {}

  @Autowired
  Questions questions;

  @Autowired
  ScoreStore scoreStore;

  public Map<String, Integer> save(String gameId, String name) {
    String cleanName = name == null ? "" : name.strip();
    if (cleanName.isEmpty() || cleanName.length() > MAX_NAME_LENGTH) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must be 1 to 20 characters");
    }

    QuestionData game = questions.findGame(gameId);
    if (game.getFinishedAt() == null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Quiz isn't finished");
    }

    Score score = new Score(
        game.getUserLevel(), gameId, cleanName, game.getScoreCount(), game.getFinishedAt());
    if (!scoreStore.save(score)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Score already saved");
    }

    return Map.of("place", scoreStore.place(score));
  }

  public List<Row> top(String level) {
    return scoreStore.top(level, ROWS).stream()
        .map(score -> new Row(score.name(), score.score()))
        .toList();
  }
}
