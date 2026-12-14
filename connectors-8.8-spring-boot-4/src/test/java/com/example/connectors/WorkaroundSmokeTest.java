package com.example.connectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import io.camunda.client.jobhandling.JobWorkerManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {
      "camunda.client.request-timeout=PT1S",
      "management.endpoint.health.show-components=always"
    })
@AutoConfigureMockMvc
class WorkaroundSmokeTest {

  @Autowired JobWorkerManager jobWorkerManager;
  @Autowired MockMvc mockMvc;

  @Test
  void startsOnSpringBoot4WithOutboundConnectorWorker() throws Exception {
    assertThat(SpringBootVersion.getVersion()).startsWith("4.");
    assertThat(jobWorkerManager.findJobWorkerConfigByName("MY_CONNECTOR")).isPresent();
    // No cluster runs, so the status is DOWN. Only make sure that the component exists.
    mockMvc.perform(get("/actuator/health")).andExpect(jsonPath("$.components.zeebeClient").exists());
  }
}
