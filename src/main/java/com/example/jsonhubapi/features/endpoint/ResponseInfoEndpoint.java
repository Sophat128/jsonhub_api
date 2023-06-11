package com.example.jsonhubapi.features.endpoint;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseInfoEndpoint {
    UUID endpointId;
    LocalDateTime createdDate;
    String method;
    Object header;
    Object responseBody;
}
