package com.example.jsonhubapi.features.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.UUID;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AllInfoController {
    private String projectId;
    private List<ControllerInfo> controllerInfo;
}
