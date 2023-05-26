package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseProjectAndControllerInfo {
    private String projectName;
    private Integer countController;
    private List<ResponseControllerInfo> controllerInfo;
}
