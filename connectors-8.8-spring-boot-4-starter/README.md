# Connectors 8.8 on Spring Boot 4.1

This example runs a Connectors 8.8 app on Spring Boot 4.1. It uses
`spring-boot-4-starter-camunda-connectors`, the Spring Boot 4 variant of the connectors starter.

> [!IMPORTANT]
> `spring-boot-4-starter-camunda-connectors` is not released yet. This example uses
> `8.8.0-SNAPSHOT` from the connectors snapshot repository. When the starter is released, set
> `version.connectors` in [pom.xml](pom.xml) to the release version. Then remove the repository.

This example uses Spring Boot 4.1, because of the support windows:

- Open-source support for Spring Boot 4.0 ends in December 2026.
- Open-source support for Spring Boot 4.1 continues after the end of the Camunda 8.8 support
  window (April 2027).

The starter builds on Spring Boot 4.0 by default, the same as the 8.8 Camunda client starter.
CI also tests it on Spring Boot 4.1.

## Versions

| Component                                   | Version          |
|---------------------------------------------|------------------|
| Spring Boot                                 | 4.1.3            |
| `spring-boot-4-starter-camunda-connectors`  | 8.8.0-SNAPSHOT   |
| `connector-webhook`                         | 8.8.0-SNAPSHOT   |
| Camunda 8.8 (Camunda Process Test engine)   | 8.8.49           |

## Set up your app

1. Use the Spring Boot 4.1 parent or BOM.
2. Add `io.camunda.connector:spring-boot-4-starter-camunda-connectors`. This starter replaces
   `spring-boot-starter-camunda-connectors`. It includes `camunda-spring-boot-4-starter`.
3. Add the connectors that your app runs. This example adds `connector-webhook`.

You do not need exclusions, extra classes, or extra properties. Inbound connectors (webhook and
polling), outbound connectors, and the health indicators work with the default settings.

## What the example shows

- `SampleOutboundConnector` is a custom outbound connector.
- [application.properties](src/main/resources/application.properties) adds the `zeebeClient` and
  `processDefinitionImport` health indicators to the readiness group.

`SampleAppTest` uses Camunda Process Test. A Camunda 8.8 engine runs in Testcontainers. The test
checks these items:

- The app runs on Spring Boot 4.1.
- An outbound connector job completes.
- A webhook request starts a process instance. The request has the header `Sample`. The
  activation condition reads it as `request.headers.sample`.
- The readiness group is `UP`.

## Run the tests

You need Java 21 and Docker.

```shell
mvn verify
```

## Header names in webhook expressions

Use lower case for header names in webhook expressions, for example
`request.headers.authorization`. The runtime gives all header names in lower case.

## Workaround for released 8.8 versions

[connectors-8.8-spring-boot-4](../connectors-8.8-spring-boot-4) shows a workaround for the
released 8.8 connectors starter. Use the workaround only until the Spring Boot 4 starter is
released.
