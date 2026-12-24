package com.UnitedBE.Client;

import java.util.HashMap;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class Questions {
  Random rn = new Random();
  
  @Autowired
  QuestionSelect questionSelect;

  @Autowired
  GetFileData getFileData;

  @Autowired
  GameStore gameStore;

  public HashMap<String, String> levelQuestion(String level, String environment, String gameId) {
    QuestionData game = findGame(gameId);
    if (game.getCurrentQuestion() != null && level.equals(game.getUserLevel())) {
      return game.getCurrentQuestion();
    }

    HashMap<String, String> question = nextQuestion(game, level, environment);
    question.put("score", game.getScoreCount().toString());
    question.remove("correct");
    game.setCurrentQuestion(question);
    return question;
  }

  private HashMap<String, String> nextQuestion(QuestionData game, String level, String environment) {
    game.setUserEnvironment(environment);
    game.setUserLevel(level);
    game.setQuestionCount();

    List<?> questions = getFileData.selectFile(level, environment);
    HashMap<String, String> question = questionSelect.getQuestion(questions, game.selectNumber(questions.size()));
    question.put("questionCount", game.getQuestionCount().toString());
    return question;
  }

  public HashMap<String, String> checkAnswer(String body, String gameId) {
    QuestionData game = findGame(gameId);
    HashMap<String, String> response = getFileData.checkAnswer(game, body);
    game.setCurrentQuestion(null);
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

  private QuestionData findGame(String gameId) {
    QuestionData game = gameStore.get(gameId);
    if (game == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found");
    }
    return game;
  }
}
