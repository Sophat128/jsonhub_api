package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EndpointResponse {
    private String httpMethod;
    private String route;
    private Object responseBody;
    private Object requestBody;
    private String mockIdentify;
    private UUID endpointId;
    private Object header;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
