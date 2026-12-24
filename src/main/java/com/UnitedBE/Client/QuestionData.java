package com.UnitedBE.Client;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class QuestionData {
  Integer scoreCount = 0;
  Integer questionCount = 0;
  Random rn = new Random();
  String userEnvironment;
  String userLevel;
  String correctAnswer;
  HashMap<String, String> currentQuestion;
  ArrayList<Integer> questionsSelected = new ArrayList<Integer>();
  volatile Instant lastUsed = Instant.now();

  public void setLastUsed(Instant lastUsed) {
    this.lastUsed = lastUsed;
  }

  public Instant getLastUsed() {
    return lastUsed;
  }

  public void setUserLevel(String level) {
    this.userLevel = level;
  } 

  public void setUserEnvironment(String environment) {
    this.userEnvironment = environment;
  }

  public void setCorrectAnswer(String correctAnswer) {
    this.correctAnswer = correctAnswer;
  }

  public String getCorrectAnswer() {
    return correctAnswer;
  }

  public void setCurrentQuestion(HashMap<String, String> currentQuestion) {
    this.currentQuestion = currentQuestion;
  }

  public HashMap<String, String> getCurrentQuestion() {
    return currentQuestion;
  }

  public String getUserLevel() {
    return userLevel;
  }

  public String getUserEnvrironment() {
    return userEnvironment;
  }

  public void setQuestionCount() {
    questionCount += 1;
  }

  public Integer getQuestionCount() {
    return questionCount;
  }

  public void setScoreCount() {
    scoreCount += 1;
  }

  public Integer getScoreCount() {
    return scoreCount;
  }

  public Integer selectNumber(int total) {
    Integer newNumber = rn.nextInt(total);
    if (questionCount <=1) {
      questionsSelected.clear();
    }

    if (questionsSelected.contains(newNumber)) {
      selectNumber(total);
    } else {
      questionsSelected.add(newNumber);
    }

    return questionsSelected.get(questionsSelected.size() -1);
  }
}
