package com.UnitedBE.Client;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class QuestionData {
  Integer scoreCount = 0;
  Integer questionCount = 0;
  Random rn = new Random();
  String userLevel;
  String correctAnswer;
  HashMap<String, Object> currentQuestion;
  ArrayList<Integer> questionsSelected = new ArrayList<Integer>();
  volatile Instant lastUsed = Instant.now();
  Instant finishedAt;

  public void setLastUsed(Instant lastUsed) {
    this.lastUsed = lastUsed;
  }

  public Instant getLastUsed() {
    return lastUsed;
  }

  public void setFinishedAt(Instant finishedAt) {
    this.finishedAt = finishedAt;
  }

  public Instant getFinishedAt() {
    return finishedAt;
  }

  public void setUserLevel(String level) {
    this.userLevel = level;
  } 

  public void setCorrectAnswer(String correctAnswer) {
    this.correctAnswer = correctAnswer;
  }

  public String getCorrectAnswer() {
    return correctAnswer;
  }

  public void setCurrentQuestion(HashMap<String, Object> currentQuestion) {
    this.currentQuestion = currentQuestion;
  }

  public HashMap<String, Object> getCurrentQuestion() {
    return currentQuestion;
  }

  public String getUserLevel() {
    return userLevel;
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

  public ArrayList<Integer> getQuestionsSelected() {
    return questionsSelected;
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
