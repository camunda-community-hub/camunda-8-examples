package io.camunda.community.examples.connectors;

import static io.camunda.process.test.api.CamundaAssert.assertThat;
import static io.camunda.process.test.api.CamundaAssert.assertThatProcessInstance;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import io.camunda.client.CamundaClient;
import io.camunda.process.test.api.CamundaSpringProcessTest;
import io.camunda.process.test.api.assertions.ProcessInstanceSelectors;
import io.camunda.zeebe.model.bpmn.Bpmn;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.json.JsonMapper;

/** Sanity check of the Spring Boot 4 connectors starter in a client app. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@CamundaSpringProcessTest
class SampleAppTest {

  // Jackson 3, the default of Spring Boot 4.
  private static final JsonMapper JSON = JsonMapper.builder().build();
  private static final HttpClient HTTP = HttpClient.newHttpClient();

  @Autowired CamundaClient client;

  @LocalServerPort int port;

  @Test
  void runsOnSpringBoot41() {
    assertThat(SpringBootVersion.getVersion()).startsWith("4.1.");
  }

  @Test
  void executesOutboundConnectorJob() {
    var model =
        Bpmn.createExecutableProcess("outbound-sample")
            .startEvent()
            .serviceTask(
                "connector",
                t ->
                    t.zeebeJobType("io.camunda.community.examples:sample:1")
                        .zeebeTaskHeader("resultVariable", "result"))
            .endEvent()
            .done();
    client.newDeployResourceCommand().addProcessModel(model, "outbound.bpmn").send().join();

    var instance =
        client
            .newCreateInstanceCommand()
            .bpmnProcessId("outbound-sample")
            .latestVersion()
            .send()
            .join();

    assertThat(instance).isCompleted().hasVariable("result", Map.of("ok", true));
  }

  @Test
  void startsProcessFromWebhookWithMixedCaseHeader() throws Exception {
    var model =
        Bpmn.createExecutableProcess("webhook-sample")
            .startEvent("webhook")
            .zeebeProperty("inbound.type", "io.camunda:webhook:1")
            .zeebeProperty("inbound.method", "any")
            .zeebeProperty("inbound.context", "sample")
            .zeebeProperty("inbound.shouldValidateHmac", "disabled")
            .zeebeProperty("inbound.auth.type", "NONE")
            .zeebeProperty("activationCondition", "=request.headers.sampleheader = \"hello\"")
            .zeebeProperty("resultVariable", "result")
            .zeebeProperty(
                "resultExpression",
                "={key: request.body.key, header: request.headers.sampleheader}")
            .zeebeProperty("inbound.responseExpression", "={body: {received: true}}")
            .endEvent()
            .done();
    client.newDeployResourceCommand().addProcessModel(model, "webhook.bpmn").send().join();

    // The importer polls the process definitions, then activates the webhook.
    await()
        .atMost(Duration.ofSeconds(60))
        .pollInterval(Duration.ofSeconds(1))
        .until(() -> get("/inbound-instances").contains("\"sample\""));

    var response =
        HTTP.send(
            HttpRequest.newBuilder(URI.create(url("/inbound/sample")))
                .header("Content-Type", "application/json")
                .header("SampleHeader", "hello")
                .POST(HttpRequest.BodyPublishers.ofString("{\"key\":\"value\"}"))
                .build(),
            HttpResponse.BodyHandlers.ofString());

    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(JSON.readTree(response.body()).get("received").asBoolean()).isTrue();
    // The result expression writes its entries as process variables.
    assertThatProcessInstance(ProcessInstanceSelectors.byProcessId("webhook-sample"))
        .isCompleted()
        .hasVariable("key", "value")
        .hasVariable("header", "hello");
  }

  @Test
  void reportsHealthUp() throws Exception {
    // Camunda Process Test gives the app a CamundaClient that works only during a test method.
    // The processDefinitionImport indicator is UP after the first import in this test.
    await()
        .atMost(Duration.ofSeconds(30))
        .pollInterval(Duration.ofSeconds(1))
        .until(
            () ->
                JSON.readTree(get("/actuator/health/readiness"))
                    .get("status")
                    .asString()
                    .equals("UP"));
    var health = JSON.readTree(get("/actuator/health/readiness"));
    assertThat(health.get("components").has("zeebeClient")).isTrue();
    assertThat(health.get("components").has("processDefinitionImport")).isTrue();
  }

  private String url(String path) {
    return "http://localhost:" + port + path;
  }

  private String get(String path) throws Exception {
    return HTTP.send(
            HttpRequest.newBuilder(URI.create(url(path))).GET().build(),
            HttpResponse.BodyHandlers.ofString())
        .body();
  }
}
