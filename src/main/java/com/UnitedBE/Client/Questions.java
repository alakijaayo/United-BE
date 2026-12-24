package com.UnitedBE.Client;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class Questions {
  private static final int QUIZ_LENGTH = 25;
  
  @Autowired
  QuestionSelect questionSelect;

  @Autowired
  GetFileData getFileData;

  @Autowired
  GameStore gameStore;

  public HashMap<String, Object> levelQuestion(String level, String gameId) {
    QuestionData game = findGame(gameId);
    if (game.getUserLevel() != null && !level.equals(game.getUserLevel())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Game is on another level");
    }
    if (game.getCurrentQuestion() != null) {
      return game.getCurrentQuestion();
    }
    if (game.getQuestionCount() == QUIZ_LENGTH) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Quiz is finished");
    }

    HashMap<String, Object> question = nextQuestion(game, level);
    question.put("score", game.getScoreCount().toString());
    question.remove("correct");
    game.setCurrentQuestion(question);
    gameStore.save(gameId, game);
    return question;
  }

  private HashMap<String, Object> nextQuestion(QuestionData game, String level) {
    game.setUserLevel(level);
    game.setQuestionCount();

    List<?> questions = getFileData.selectFile(level);
    HashMap<String, Object> question = questionSelect.getQuestion(questions, game.selectNumber(questions.size()));
    question.put("questionCount", game.getQuestionCount().toString());
    return question;
  }

  public HashMap<String, String> checkAnswer(String body, String gameId) {
    QuestionData game = findGame(gameId);
    if (game.getCurrentQuestion() == null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Question already answered");
    }

    HashMap<String, String> response = getFileData.checkAnswer(game, body);
    game.setCurrentQuestion(null);
    if (game.getQuestionCount() == QUIZ_LENGTH) {
      game.setFinishedAt(Instant.now());
    }
    gameStore.save(gameId, game);
    return response;
  }

  public HashMap<String, String> getGame(String gameId) {
    QuestionData game = findGame(gameId);
    HashMap<String, String> response = new HashMap<>();
    response.put("questionCount", game.getQuestionCount().toString());
    response.put("score", game.getScoreCount().toString());
    response.put("link", "/" + game.getUserLevel());
    response.put("answer", game.getCorrectAnswer());
    return response;
  }

  QuestionData findGame(String gameId) {
    QuestionData game = gameStore.get(gameId);
    if (game == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found");
    }
    return game;
  }
}
