package com.UnitedBE.Client;

import java.nio.file.Paths;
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

  
  public List<?> selectFile(String level, String environment) {
    String url;
    if(environment.equals("development")) {
      url = "src/main/resources/data/" + level + ".json";
    } else {
      url = "/home/ec2-user/server/" + level + ".json";
    }
    
    Map<?, ?> map = mapper.readValue(Paths.get(url).toFile(), Map.class);
    return (List<?>) map.get(level);
  }

  public HashMap<String, String> checkAnswer(QuestionData questionData, String body) {   
    JsonNode answer;
    try {
      answer = mapper.readTree(body);
    } catch (JacksonException e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer is not valid JSON", e);
    }

    Integer number = answer.get("number").asInt() - 1;
    String userChoice = answer.get("userChoice").asString();

    Object data = selectFile(questionData.getUserLevel(), questionData.getUserEnvrironment());
    HashMap<String, String> question = questionSelect.getQuestion(data, number);
    HashMap<String, String> response = new HashMap<>();
    response.put("level", "/" + questionData.getUserLevel());
    questionData.setCorrectAnswer(question.get("correct"));
    if (question.get("correct").equals(userChoice)) {
      questionData.setScoreCount();
      response.put("url", "/correct");
    } else {
      response.put("url", "/incorrect");
      response.put("answer", question.get("correct"));
    } 
    
    response.put("score", questionData.getScoreCount().toString());
   return response;
  }
}
