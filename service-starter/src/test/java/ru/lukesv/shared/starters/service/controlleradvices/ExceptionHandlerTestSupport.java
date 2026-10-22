package ru.lukesv.shared.starters.service.controlleradvices;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.StreamSupport;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import ru.lukesv.shared.starters.service.codes.ServiceError;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Общие помощники тестов перехватчика исключений. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class ExceptionHandlerTestSupport {
  // region Constants

  private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

  // endregion
  // region Test sources

  /** Сервисная ошибка, для которой нет текста в бандле сообщений. */
  enum UnknownMessageError implements ServiceError {
    INSTANCE;

    @Override
    public String getCode() {
      return "999.0001";
    }

    @Override
    public String getMessageKey() {
      return "test.unknownMessage";
    }
  }

  static MessageSource createMessageSource() {
    ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
    messageSource.setBasenames("shared_messages/messages");
    messageSource.setDefaultEncoding("UTF-8");
    return messageSource;
  }

  static CustomizedResponseEntityExceptionHandler createStarterAdvice() {
    return new CustomizedResponseEntityExceptionHandler(createMessageSource());
  }

  static MockMvc createMockMvc(Object controller) {
    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();

    return MockMvcBuilders.standaloneSetup(controller)
        .setControllerAdvice(createStarterAdvice())
        .setValidator(validator)
        .build();
  }

  static MockHttpServletResponse perform(
      MockMvc mockMvc, RequestBuilder request, int expectedStatus) throws Exception {
    MockHttpServletResponse response = mockMvc.perform(request).andReturn().getResponse();
    assertThat(response.getStatus()).isEqualTo(expectedStatus);
    return response;
  }

  static JsonNode performAndReadBody(MockMvc mockMvc, RequestBuilder request, int expectedStatus)
      throws Exception {
    return readBody(perform(mockMvc, request, expectedStatus));
  }

  static JsonNode readBody(MockHttpServletResponse response) throws Exception {
    return JSON_MAPPER.readTree(response.getContentAsString());
  }

  static String errorCode(JsonNode body) {
    return body.path("errorCode").asString();
  }

  static List<String> requestParameterNames(JsonNode body) {
    JsonNode names = body.path("errorData").path("requestParameterNames");
    return StreamSupport.stream(names.spliterator(), false).map(JsonNode::asString).toList();
  }

  static String requestParameterName(JsonNode body) {
    return body.path("errorData").path("requestParameterName").asString();
  }

  // endregion
}
