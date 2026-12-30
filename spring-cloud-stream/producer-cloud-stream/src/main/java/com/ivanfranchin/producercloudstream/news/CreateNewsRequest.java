package com.ivanfranchin.producercloudstream.news;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record CreateNewsRequest(@NotBlank String source, @NotBlank String title) {

  public News toDomain() {
    return new News(UUID.randomUUID().toString(), source, title);
  }
}
