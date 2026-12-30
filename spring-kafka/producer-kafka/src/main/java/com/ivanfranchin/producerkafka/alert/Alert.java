package com.ivanfranchin.producerkafka.alert;

public record Alert(String id, Integer level, String message) {}
