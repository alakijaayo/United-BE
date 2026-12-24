package com.UnitedBE.Client;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!lambda")
public class MemoryScoreStore implements ScoreStore {
  private final Map<String, Score> scores = new ConcurrentSkipListMap<>();

  @Override
  public boolean save(Score score) {
    return scores.putIfAbsent(score.position(), score) == null;
  }

  @Override
  public List<Score> top(String level, int count) {
    return forLevel(level).limit(count).toList();
  }

  @Override
  public int place(Score score) {
    long better = forLevel(score.level())
        .filter(other -> other.position().compareTo(score.position()) < 0)
        .count();

    return (int) better + 1;
  }

  private Stream<Score> forLevel(String level) {
    return scores.values().stream().filter(score -> score.level().equals(level));
  }
}
