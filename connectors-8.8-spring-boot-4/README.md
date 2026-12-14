# Connectors 8.8 on Spring Boot 4 (workaround)

This example runs `spring-boot-starter-camunda-connectors` 8.8 on Spring Boot 4.

Camunda 8.8 has no Spring Boot 4 variant of the connectors starter. The starter uses the
Spring Boot 3 Camunda starter and the Spring Boot 3 actuator API. For these reasons, the starter
does not start on Spring Boot 4. This example shows a workaround for an app that runs
**outbound connectors only**.

> [!IMPORTANT]
> This is a community workaround. Camunda does not support this configuration.
> If you can upgrade to Camunda 8.9, use Connectors 8.9. Connectors 8.9 uses Spring Boot 4.

## Tested versions

| Component                                 | Version |
|-------------------------------------------|---------|
| Spring Boot                               | 4.0.10  |
| `spring-boot-starter-camunda-connectors`  | 8.8.32  |
| `camunda-spring-boot-4-starter`           | 8.8.49  |
| Camunda 8.8 (Camunda Process Test engine) | 8.8.49  |

## Apply the workaround

1. In [pom.xml](pom.xml), exclude `io.camunda:camunda-spring-boot-starter` from
   `spring-boot-starter-camunda-connectors`.
2. Add `io.camunda:camunda-spring-boot-4-starter`. Use the 8.8 patch version of your cluster.
3. In [application.properties](src/main/resources/application.properties), exclude
   `io.camunda.connector.runtime.ConnectorsObservabilityAutoConfiguration`.
   Its health indicators use the Spring Boot 3 actuator API.
4. Add [ConnectorsSpringBoot4Workaround](src/main/java/com/example/connectors/ConnectorsSpringBoot4Workaround.java).
   On Spring Boot 4, the order of the auto-configurations changes. Then two starters register
   a bean with the name `camundaJsonMapper`, and the app does not start. This class declares
   the bean that the connectors starter registers on Spring Boot 3.
5. Disable inbound connectors. Set `camunda.connector.polling.enabled=false` and
   `camunda.connector.webhook.enabled=false`. See [Limitations](#limitations).
6. Optional: add [ZeebeHealthIndicator](src/main/java/com/example/connectors/ZeebeHealthIndicator.java).
   It replaces the Zeebe health indicator that step 3 removes. It uses the Spring Boot 4 health API.

## Limitations

- The workaround supports outbound connectors only. We did not test webhooks on Spring Boot 4.
  Spring Boot 4 has two changes that can affect webhooks:
  - Tomcat 11 keeps the case of header names. The 8.8 webhook expressions expect lower case.
  - Spring MVC uses Jackson 3. The 8.8 connectors use Jackson 2.
- The `ProcessDefinitionImportHealthIndicator` and the context-aware Logback metrics of the
  connectors starter are not available.

## Run the tests

The tests need Docker. `WorkaroundProcessTest` starts a Camunda 8.8 engine with
[Camunda Process Test](https://docs.camunda.io/docs/8.8/apis-tools/testing/getting-started/).
Then it runs a job with the outbound connector.

```shell
mvn test
```
