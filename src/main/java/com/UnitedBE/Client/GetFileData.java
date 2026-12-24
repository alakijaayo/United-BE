package com.UnitedBE.Client;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class GetFileData {
  private final ObjectMapper mapper = new ObjectMapper();

  @Autowired
  QuestionSelect questionSelect;

  
  public List<?> selectFile(String level) {
    InputStream file = GetFileData.class.getResourceAsStream("/data/" + level + ".json");

    Map<?, ?> map = mapper.readValue(file, Map.class);
    return (List<?>) map.get(level);
  }

  public HashMap<String, String> checkAnswer(QuestionData questionData, String body) {   
    JsonNode answer;
    try {
      answer = mapper.readTree(body);
    } catch (JacksonException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer is not valid JSON", e);
    }

    Integer number = (Integer) questionData.getCurrentQuestion().get("number") - 1;
    String userChoice = answer.get("userChoice").asString();

    Object data = selectFile(questionData.getUserLevel());
    HashMap<String, Object> question = questionSelect.getQuestion(data, number);
    String correct = (String) question.get("correct");
    HashMap<String, String> response = new HashMap<>();
    response.put("level", "/" + questionData.getUserLevel());
    questionData.setCorrectAnswer(correct);
    if (correct.equals(userChoice)) {
      questionData.setScoreCount();
      response.put("url", "/correct");
    } else {
      response.put("url", "/incorrect");
      response.put("answer", correct);
    } 
    
    response.put("score", questionData.getScoreCount().toString());
   return response;
  }
}
