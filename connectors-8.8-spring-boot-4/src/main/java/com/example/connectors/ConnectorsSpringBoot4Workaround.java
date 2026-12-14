package com.example.connectors;

import io.camunda.client.impl.CamundaObjectMapper;
import io.camunda.connector.document.jackson.JacksonModuleDocumentSerializer;
import io.camunda.connector.feel.jackson.JacksonModuleFeelFunction;
import io.camunda.connector.jackson.ConnectorsObjectMapperSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Workaround for spring-boot-starter-camunda-connectors 8.8.x on Spring Boot 4.
 *
 * <p>On Spring Boot 4, the auto-configuration order between the connectors starter and the Camunda
 * client starter changes. Both then register a bean named "camundaJsonMapper" and startup fails.
 * This bean is the same one the connectors starter registers on Spring Boot 3. When it is declared
 * here, both auto-configurations back off.
 */
@Configuration(proxyBeanMethods = false)
public class ConnectorsSpringBoot4Workaround {

  @Bean(name = "camundaJsonMapper")
  public CamundaObjectMapper camundaJsonMapper() {
    return new CamundaObjectMapper(
        ConnectorsObjectMapperSupplier.getCopy()
            .registerModules(new JacksonModuleFeelFunction(), new JacksonModuleDocumentSerializer()));
  }
}
