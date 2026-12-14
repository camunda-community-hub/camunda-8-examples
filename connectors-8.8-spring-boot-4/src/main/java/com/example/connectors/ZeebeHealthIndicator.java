package com.example.connectors;

import io.camunda.client.CamundaClient;
import io.camunda.client.api.response.BrokerInfo;
import io.camunda.client.api.response.PartitionBrokerHealth;
import io.camunda.client.api.response.PartitionInfo;
import java.util.Collection;
import java.util.Map;
import org.springframework.boot.health.contributor.AbstractHealthIndicator;
import org.springframework.boot.health.contributor.Health;
import org.springframework.stereotype.Component;

/** Replaces the Zeebe health indicator of the connectors starter. Uses the Spring Boot 4 API. */
@Component("zeebeClientHealthIndicator")
public class ZeebeHealthIndicator extends AbstractHealthIndicator {

  private final CamundaClient camundaClient;

  public ZeebeHealthIndicator(CamundaClient camundaClient) {
    this.camundaClient = camundaClient;
  }

  @Override
  protected void doHealthCheck(Health.Builder builder) {
    var topology = camundaClient.newTopologyRequest().send().join();
    var numBrokers = topology.getBrokers().size();
    var anyPartitionHealthy =
        topology.getBrokers().stream()
            .map(BrokerInfo::getPartitions)
            .flatMap(Collection::stream)
            .map(PartitionInfo::getHealth)
            .anyMatch(health -> health == PartitionBrokerHealth.HEALTHY);
    var details = Map.of("numBrokers", numBrokers, "anyPartitionHealthy", anyPartitionHealthy);
    if (numBrokers > 0 && anyPartitionHealthy) {
      builder.up().withDetails(details);
    } else {
      builder.down().withDetails(details);
    }
  }
}
