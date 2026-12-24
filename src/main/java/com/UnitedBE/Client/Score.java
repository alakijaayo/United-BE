package com.UnitedBE.Client;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public record Score(String level, String gameId, String name, int score, Instant finishedAt) {

  public String position() {
    int wrong = 25 - score;
    String missed = String.format("%02d", wrong);
    String time = finishedAt.truncatedTo(ChronoUnit.SECONDS).toString();

    return missed + "#" + time + "#" + gameId;
  }
}
