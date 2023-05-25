package com.example.jsonhubapi.features.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseInfoController {
    private String controllerName;
    private Integer countEndpointController;
}
