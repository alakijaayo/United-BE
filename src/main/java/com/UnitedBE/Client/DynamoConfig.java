package com.UnitedBE.Client;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@Configuration
@Profile("lambda")
public class DynamoConfig {

  @Bean
  public DynamoDbClient dynamoDbClient() {
    return DynamoDbClient.create();
  }
}
