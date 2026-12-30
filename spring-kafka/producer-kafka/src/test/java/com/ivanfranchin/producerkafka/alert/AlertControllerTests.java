package com.ivanfranchin.producerkafka.alert;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

/**
 * The tests in this class are identical to the ones in AlertControllerTests of
 * producer-cloud-stream application
 */
@WebMvcTest(AlertController.class)
class AlertControllerTests {

  @Autowired private MockMvcTester mockMvcTester;

  @Autowired private JsonMapper jsonMapper;

  @MockitoBean private AlertEventEmitter alertEventEmitter;

  @Test
  void testPublish() {
    CreateAlertRequest request = new CreateAlertRequest(1, "message");

    MvcTestResult result =
        mockMvcTester
            .post()
            .uri("/api/alerts")
            .accept(MediaType.APPLICATION_JSON)
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonMapper.writeValueAsString(request))
            .exchange();

    assertThat(result).hasStatus(HttpStatus.CREATED);
    assertThat(result)
        .bodyJson()
        .convertTo(Alert.class)
        .satisfies(alert -> {
          assertThat(alert.id()).isNotNull();
          assertThat(alert.level()).isEqualTo(request.level());
          assertThat(alert.message()).isEqualTo(request.message());
        });
  }
}
