package com.UnitedBE.Client;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class QuestionSelect {

  @SuppressWarnings("unchecked")
  public HashMap<String, Object> getQuestion(Object questions, Integer index) {
    List<HashMap<String, Object>> list = (List<HashMap<String, Object>>) questions;

    return list.get(index);
  }
}
