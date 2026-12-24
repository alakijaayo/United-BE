package com.UnitedBE.Client;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import tools.jackson.databind.ObjectMapper;

@Component
@Profile("lambda")
public class DynamoGameStore implements GameStore {
  private static final String TABLE = "united-quiz-games";
  private static final Duration MAX_IDLE = Duration.ofHours(24);

  private final ObjectMapper mapper = new ObjectMapper();
  private final DynamoDbClient dynamo;

  public DynamoGameStore(DynamoDbClient dynamo) {
    this.dynamo = dynamo;
  }

  @Override
  public String create() {
    String gameId = UUID.randomUUID().toString();
    save(gameId, new QuestionData());
    return gameId;
  }

  @Override
  public QuestionData get(String gameId) {
    GetItemResponse response = dynamo.getItem(request -> request
        .tableName(TABLE)
        .key(Map.of("gameId", AttributeValue.fromS(gameId)))
        .consistentRead(true));

    if (!response.hasItem()) {
      return null;
    }
    return mapper.readValue(response.item().get("game").s(), QuestionData.class);
  }

  @Override
  public void save(String gameId, QuestionData game) {
    game.setLastUsed(Instant.now());
    long expiresAt = Instant.now().plus(MAX_IDLE).getEpochSecond();

    dynamo.putItem(request -> request
        .tableName(TABLE)
        .item(Map.of(
            "gameId", AttributeValue.fromS(gameId),
            "game", AttributeValue.fromS(mapper.writeValueAsString(game)),
            "expiresAt", AttributeValue.fromN(Long.toString(expiresAt)))));
  }
}
