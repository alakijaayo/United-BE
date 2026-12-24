package com.UnitedBE.Client;

import java.util.List;

public interface ScoreStore {
  boolean save(Score score);

  List<Score> top(String level, int count);

  int place(Score score);
}