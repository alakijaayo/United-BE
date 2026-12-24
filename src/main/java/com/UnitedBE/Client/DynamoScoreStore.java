package com.UnitedBE.Client;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;
import software.amazon.awssdk.services.dynamodb.model.Select;

@Component
@Profile("lambda")
public class DynamoScoreStore implements ScoreStore {
  private static final String TABLE = "united-quiz-scores";

  private final DynamoDbClient dynamo;

  public DynamoScoreStore(DynamoDbClient dynamo) {
    this.dynamo = dynamo;
  }

  @Override
  public boolean save(Score score) {
    try {
      dynamo.putItem(request -> request
          .tableName(TABLE)
          .item(Map.of(
              "level", AttributeValue.fromS(score.level()),
              "position", AttributeValue.fromS(score.position()),
              "gameId", AttributeValue.fromS(score.gameId()),
              "name", AttributeValue.fromS(score.name()),
              "score", AttributeValue.fromN(Integer.toString(score.score())),
              "finishedAt", AttributeValue.fromS(score.finishedAt().toString())))
          .conditionExpression("attribute_not_exists(gameId)"));
      return true;
    } catch (ConditionalCheckFailedException e) {
      return false;
    }
  }

  @Override
  public List<Score> top(String level, int count) {
    return dynamo.query(request -> request
        .tableName(TABLE)
        .keyConditionExpression("#level = :level")
        .expressionAttributeNames(Map.of("#level", "level"))
        .expressionAttributeValues(Map.of(":level", AttributeValue.fromS(level)))
        .limit(count)
        .consistentRead(true))
        .items().stream().map(this::toScore).toList();
  }

  @Override
  public int place(Score score) {
    int better = dynamo.queryPaginator(request -> request
        .tableName(TABLE)
        .keyConditionExpression("#level = :level AND #position < :position")
        .expressionAttributeNames(Map.of("#level", "level", "#position", "position"))
        .expressionAttributeValues(Map.of(
            ":level", AttributeValue.fromS(score.level()),
            ":position", AttributeValue.fromS(score.position())))
        .select(Select.COUNT)
        .consistentRead(true))
        .stream().mapToInt(QueryResponse::count).sum();

    return better + 1;
  }

  private Score toScore(Map<String, AttributeValue> item) {
    return new Score(
        item.get("level").s(),
        item.get("gameId").s(),
        item.get("name").s(),
        Integer.parseInt(item.get("score").n()),
        Instant.parse(item.get("finishedAt").s()));
  }
}
