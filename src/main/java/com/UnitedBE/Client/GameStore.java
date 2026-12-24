package com.UnitedBE.Client;

public interface GameStore {
  String create();

  QuestionData get(String gameId);

  void save(String gameId, QuestionData game);
}
