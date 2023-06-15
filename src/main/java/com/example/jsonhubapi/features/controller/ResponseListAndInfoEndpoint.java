package com.example.jsonhubapi.features.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseListAndInfoEndpoint {
    UUID endpointId;
    LocalDateTime createdDate;
    String method;
    String mockIdentify;
    String route;
    Object header;
    Object responseBody;
    Object requestBody;
}
