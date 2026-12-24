package com.UnitedBE.Client;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class GameStore {
  private static final Duration MAX_IDLE = Duration.ofHours(24);

  private final Map<String, QuestionData> games = new ConcurrentHashMap<>();

  public String create() {
    removeOldGames();

    String gameId = UUID.randomUUID().toString();
    games.put(gameId, new QuestionData());
    return gameId;
  }

  public QuestionData get(String gameId) {
    QuestionData game = games.get(gameId);
    if (game != null) {
      game.setLastUsed(Instant.now());
    }
    return game;
  }

  private void removeOldGames() {
    Instant cutoff = Instant.now().minus(MAX_IDLE);
    games.values().removeIf(game -> game.getLastUsed().isBefore(cutoff));
  }
}