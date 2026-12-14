package com.example.connectors;

import io.camunda.connector.api.annotation.OutboundConnector;
import io.camunda.connector.api.outbound.OutboundConnectorContext;
import io.camunda.connector.api.outbound.OutboundConnectorFunction;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
@OutboundConnector(name = "MY_CONNECTOR", type = "com.example:my-connector:1", inputVariables = {})
public class MyOutboundConnector implements OutboundConnectorFunction {
  @Override
  public Object execute(OutboundConnectorContext context) {
    return Map.of("ok", true);
  }
}
