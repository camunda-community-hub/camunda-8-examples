# Connectors 8.8 on Spring Boot 4.1

This example runs a Connectors 8.8 app on Spring Boot 4.1. It uses
`spring-boot-4-starter-camunda-connectors`, the Spring Boot 4 variant of the connectors starter.

This example uses Spring Boot 4.1, because of the support windows:

- Open-source support for Spring Boot 4.0 ends in December 2026.
- Open-source support for Spring Boot 4.1 continues after the end of the Camunda 8.8 support
  window (April 2027).

The starter supports Spring Boot 4.0 and 4.1.

## Versions

| Component                                   | Version          |
|---------------------------------------------|------------------|
| Spring Boot                                 | 4.1.3            |
| `spring-boot-4-starter-camunda-connectors`  | 8.8.33           |
| `connector-webhook`                         | 8.8.33           |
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
- A webhook request starts a process instance. The request has the header `SampleHeader`.
  The activation condition reads it in lower case as `request.headers.sampleheader`.
- The readiness group is `UP`.

## Run the tests

You need Java 21 and Docker.

```shell
mvn verify
```

## Run the app against a cluster

The app listens on port 8085, because port 8080 is the REST port of a local Camunda cluster.
Set the `camunda.client.*` properties for your cluster. For example, for a local cluster without
authentication:

```properties
camunda.client.mode=self-managed
camunda.client.grpc-address=http://localhost:26500
camunda.client.rest-address=http://localhost:8080
```

Then start the app:

```shell
mvn spring-boot:run
```

## Header names in webhook expressions

Use lower case for header names in webhook expressions, for example
`request.headers.authorization`. The runtime gives all header names in lower case.
