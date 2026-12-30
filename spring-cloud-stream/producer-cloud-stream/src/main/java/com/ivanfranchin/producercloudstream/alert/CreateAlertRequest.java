package com.ivanfranchin.producercloudstream.alert;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record CreateAlertRequest(@Min(1) @Max(5) Integer level, @NotBlank String message) {

  public Alert toDomain() {
    return new Alert(UUID.randomUUID().toString(), level, message);
  }
}
