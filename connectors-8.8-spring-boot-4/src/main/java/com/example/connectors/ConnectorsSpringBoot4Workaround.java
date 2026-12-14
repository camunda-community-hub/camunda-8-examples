package com.example.connectors;

import io.camunda.client.impl.CamundaObjectMapper;
import io.camunda.connector.document.jackson.JacksonModuleDocumentSerializer;
import io.camunda.connector.feel.jackson.JacksonModuleFeelFunction;
import io.camunda.connector.jackson.ConnectorsObjectMapperSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Workaround for spring-boot-starter-camunda-connectors 8.8 on Spring Boot 4.
 *
 * <p>On Spring Boot 4, the order of the auto-configurations changes. Then the connectors starter
 * and the Camunda client starter both register a bean named "camundaJsonMapper". The application
 * does not start.
 *
 * <p>This class declares the bean that the connectors starter registers on Spring Boot 3. Then both
 * starters do not register their own bean.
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
