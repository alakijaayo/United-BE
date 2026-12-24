package com.UnitedBE.Client;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!lambda")
public class MemoryGameStore implements GameStore {
  private static final Duration MAX_IDLE = Duration.ofHours(24);

  private final Map<String, QuestionData> games = new ConcurrentHashMap<>();

  

  @Override
  public String create() {
    removeOldGames();

    String gameId = UUID.randomUUID().toString();
    save(gameId, new QuestionData());
    return gameId;
  }

  @Override
  public QuestionData get(String gameId) {
    return games.get(gameId);
  }

  @Override
  public void save(String gameId, QuestionData game) {
    game.setLastUsed(Instant.now());
    games.put(gameId, game);
  }

  private void removeOldGames() {
    Instant cutoff = Instant.now().minus(MAX_IDLE);
    games.values().removeIf(game -> game.getLastUsed().isBefore(cutoff));
  }
}