# Connectors 8.8 on Spring Boot 4 (workaround)

This example runs `spring-boot-starter-camunda-connectors` 8.8 on Spring Boot 4.

Camunda 8.8 has no Spring Boot 4 variant of the connectors starter. The starter uses the
Spring Boot 3 Camunda starter and the Spring Boot 3 actuator API, so it does not start on
Spring Boot 4. This example shows a workaround for an **outbound-only** connectors app.

> [!IMPORTANT]
> This is a community workaround. It is not a supported configuration.
> If you can upgrade to Camunda 8.9, use Connectors 8.9. Connectors 8.9 is built on Spring Boot 4.

## Tested versions

| Component                                 | Version |
|-------------------------------------------|---------|
| Spring Boot                               | 4.0.10  |
| `spring-boot-starter-camunda-connectors`  | 8.8.32  |
| `camunda-spring-boot-4-starter`           | 8.8.49  |
| Camunda 8.8 (Camunda Process Test engine) | 8.8.49  |

## The workaround

1. In [pom.xml](pom.xml), exclude `io.camunda:camunda-spring-boot-starter` from
   `spring-boot-starter-camunda-connectors`. Add `io.camunda:camunda-spring-boot-4-starter`.
   Use the 8.8 patch version that matches your cluster.
2. In [application.properties](src/main/resources/application.properties), exclude
   `io.camunda.connector.runtime.ConnectorsObservabilityAutoConfiguration`. Its health
   indicators use the Spring Boot 3 actuator API.
3. Add [ConnectorsSpringBoot4Workaround](src/main/java/com/example/connectors/ConnectorsSpringBoot4Workaround.java).
   On Spring Boot 4 the auto-configuration order changes, and two beans named
   `camundaJsonMapper` collide. This configuration declares the bean that the connectors
   starter registers on Spring Boot 3.
4. Disable inbound connectors: `camunda.connector.polling.enabled=false` and
   `camunda.connector.webhook.enabled=false`. See [Limitations](#limitations).
5. Optional: add [ZeebeHealthIndicator](src/main/java/com/example/connectors/ZeebeHealthIndicator.java).
   It replaces the excluded Zeebe health indicator with the Spring Boot 4 health API.

## Limitations

- Outbound connectors only. Webhooks are not covered: on Spring Boot 4, Tomcat 11 keeps the
  case of header names, and Spring MVC uses Jackson 3 by default.
- The connectors' `ProcessDefinitionImportHealthIndicator` and context-aware Logback metrics
  are not available.

## Run the tests

The tests need Docker. `WorkaroundProcessTest` starts a Camunda 8.8 engine with
[Camunda Process Test](https://docs.camunda.io/docs/8.8/apis-tools/testing/getting-started/)
and runs a job with the outbound connector.

```shell
mvn test
```
