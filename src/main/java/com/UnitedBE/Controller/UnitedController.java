package com.UnitedBE.Controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.UnitedBE.Client.GameStore;
import com.UnitedBE.Client.Leaderboard;
import com.UnitedBE.Client.Questions;


@CrossOrigin(origins = {"http://localhost:3000", "http://unitedfebucket.s3-website.eu-west-2.amazonaws.com"})
@RestController
public class UnitedController {

  @Autowired
  Questions question;

  @Autowired
  GameStore gameStore;

  @Autowired
  Leaderboard leaderboard;

  @PostMapping("/start")
    public ResponseEntity<Object> start() {
      return ResponseEntity.ok(Map.of("gameId", gameStore.create()));
  }

  @GetMapping("/game/{gameId}")
    public ResponseEntity<Object> game(@PathVariable String gameId) {
      return ResponseEntity.ok(question.getGame(gameId));
  }

  @GetMapping("/easy/{gameId}")
    public ResponseEntity<Object> easyQuestion(@PathVariable String gameId) {
      return ResponseEntity.ok(question.levelQuestion("easy", gameId));
  }

  @GetMapping("/medium/{gameId}")
    public ResponseEntity<Object> mediumQuestion(@PathVariable String gameId) {
      return ResponseEntity.ok(question.levelQuestion("medium", gameId));
  }

  @GetMapping("/hard/{gameId}")
    public ResponseEntity<Object> hardQuestion(@PathVariable String gameId) {
      return ResponseEntity.ok(question.levelQuestion("hard", gameId));
  }

  @PostMapping("/checkAnswer/{gameId}")
    public ResponseEntity<Object> checkAnswer(@RequestBody String answer, @PathVariable String gameId) {
      return ResponseEntity.ok(question.checkAnswer(answer, gameId));
  }

  @PostMapping("/score/{gameId}")
  public ResponseEntity<Object> saveScore(@RequestBody Map<String, String> body, @PathVariable String gameId) {
    return ResponseEntity.ok(leaderboard.save(gameId, body.get("name")));
}

@GetMapping("/leaderboard/{level}")
  public ResponseEntity<Object> leaderboard(@PathVariable String level) {
    return ResponseEntity.ok(leaderboard.top(level));
}
}