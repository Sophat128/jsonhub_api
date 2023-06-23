package com.example.jsonhubapi.features.controller;

import com.example.jsonhubapi.features.project.EndpointResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ControllerInfo {
    private String controllerName;
    private List<EndpointResponse> endpointResponse;
}
