package io.camunda.community.examples.connectors;

import io.camunda.connector.api.annotation.OutboundConnector;
import io.camunda.connector.api.outbound.OutboundConnectorContext;
import io.camunda.connector.api.outbound.OutboundConnectorFunction;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
@OutboundConnector(
    name = "SAMPLE",
    type = "io.camunda.community.examples:sample:1",
    inputVariables = {})
public class SampleOutboundConnector implements OutboundConnectorFunction {
  @Override
  public Object execute(OutboundConnectorContext context) {
    return Map.of("ok", true);
  }
}
