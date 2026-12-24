package com.UnitedBE.Client;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class QuestionSelect {

  @SuppressWarnings("unchecked")
  public HashMap<String, String> getQuestion(Object questions, Integer index) {
    List<HashMap<String, String>> list = (List<HashMap<String, String>>) questions;

    return list.get(index);
  }
}
