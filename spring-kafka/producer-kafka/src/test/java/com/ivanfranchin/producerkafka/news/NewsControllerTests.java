package com.ivanfranchin.producerkafka.news;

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
 * The tests in this class are identical to the ones in NewsControllerTests of producer-cloud-stream
 * application
 */
@WebMvcTest(NewsController.class)
class NewsControllerTests {

  @Autowired private MockMvcTester mockMvcTester;

  @Autowired private JsonMapper jsonMapper;

  @MockitoBean private NewsEventEmitter newsEventEmitter;

  @Test
  void testPublish() {
    CreateNewsRequest request = new CreateNewsRequest("source", "title");

    MvcTestResult result =
        mockMvcTester
            .post()
            .uri("/api/news")
            .accept(MediaType.APPLICATION_JSON)
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonMapper.writeValueAsString(request))
            .exchange();

    assertThat(result).hasStatus(HttpStatus.CREATED);
    assertThat(result)
        .bodyJson()
        .convertTo(News.class)
        .satisfies(news -> {
          assertThat(news.id()).isNotNull();
          assertThat(news.source()).isEqualTo(request.source());
          assertThat(news.title()).isEqualTo(request.title());
        });
  }
}
