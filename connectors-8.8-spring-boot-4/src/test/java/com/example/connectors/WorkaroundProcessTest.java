package com.example.connectors;

import static io.camunda.process.test.api.CamundaAssert.assertThat;

import io.camunda.client.CamundaClient;
import io.camunda.process.test.api.CamundaSpringProcessTest;
import io.camunda.zeebe.model.bpmn.Bpmn;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** End-to-end test. A Camunda engine in Testcontainers runs a job with the custom connector. */
@SpringBootTest
@CamundaSpringProcessTest
class WorkaroundProcessTest {

  @Autowired CamundaClient client;

  @Test
  void executesOutboundConnectorJob() {
    var model =
        Bpmn.createExecutableProcess("boot4-connector")
            .startEvent()
            .serviceTask("connector", t -> t.zeebeJobType("com.example:my-connector:1")
                .zeebeTaskHeader("resultVariable", "result"))
            .endEvent()
            .done();
    client.newDeployResourceCommand().addProcessModel(model, "boot4.bpmn").send().join();

    var instance =
        client.newCreateInstanceCommand().bpmnProcessId("boot4-connector").latestVersion()
            .send().join();

    assertThat(instance).isCompleted().hasVariable("result", Map.of("ok", true));
  }
}
